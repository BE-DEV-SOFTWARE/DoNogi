import { useGeocode } from "@/api/apiHooks/useGeocode";
import { AdInfoRow } from "@/components/AdInfoRow/AdInfoRow";
import { Input } from "@/components/Input/Input";
import { GoogleMap, MarkerF, useJsApiLoader } from "@react-google-maps/api";
import { FormikErrors } from "formik";
import debounce from "lodash/debounce";
import { useEffect } from "react";
import { AdFormValues } from "../../types/AdForm.types";
import { FieldError } from "../../components/FieldError/FieldError";

interface AddressSectionProps {
  setValue: (
    field: string,
    value: string | string[] | number,
  ) => Promise<void> | Promise<FormikErrors<AdFormValues>>;
  values?: AdFormValues;
  errors?: FormikErrors<AdFormValues>;
  validateField: (name: string) => Promise<string | undefined> | Promise<void>;
}

const mapContainerStyle = {
  width: "25rem",
  height: "25rem",
};

export const AddressSection = ({
  setValue,
  values,
  errors,
  validateField,
}: AddressSectionProps) => {
  const { lat, lng, refetch } = useGeocode(values?.address ?? "");

  const { isLoaded } = useJsApiLoader({
    googleMapsApiKey: import.meta.env.VITE_GOOGLE_API_KEY,
    id: "google-maps-script",
  });

  useEffect(() => {
    values?.address && refetch();
    lat && setValue("lat", parseFloat(lat));
    lng && setValue("lng", parseFloat(lng));
  }, [values?.address, refetch, lat, setValue, lng]);

  const handleBlur = (event: React.FocusEvent<HTMLInputElement, Element>) => {
    debounce(() => {
      setValue(event.target.name, event.target.value);
      validateField("lat");
      validateField("lng");
    }, 3000)();
  };

  const center = {
    lat: lat ? parseFloat(lat) : 52.2297,
    lng: lng ? parseFloat(lng) : 21.0122,
  };

  return (
    <AdInfoRow label="Location:">
      <div className="flex flex-col gap-4 ">
        <Input
          onChange={handleBlur}
          name="address"
          placeholder="Adress"
          defaultValue={values?.address}
        />
        {errors?.lat || errors?.lng ? (
          <FieldError error="Address not supported" />
        ) : null}
        {isLoaded ? (
          <GoogleMap
            mapContainerStyle={mapContainerStyle}
            zoom={15}
            center={center}
            options={{
              disableDefaultUI: true,
            }}
          >
            <MarkerF position={center} />
          </GoogleMap>
        ) : null}
      </div>
    </AdInfoRow>
  );
};
