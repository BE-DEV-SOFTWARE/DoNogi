import { useCoordinates } from "@/api/hooks";
import { AdInfoRow } from "@/components/AdInfoRow/AdInfoRow";
import { Input } from "@/components/Input/Input";
import { GoogleMap, MarkerF, useJsApiLoader } from "@react-google-maps/api";
import { useEffect, useState } from "react";
import { FieldError } from "../../components/FieldError/FieldError";

interface AddressSectionProps {
  onChange: (address: string, lat: number, lng: number) => void;
  hasError: boolean;
}

const mapContainerStyle = {
  width: "25rem",
  height: "25rem",
};

const WARSAW = { lat: 52.2297, lng: 21.0122 };

export const AddressSection = ({ onChange, hasError }: AddressSectionProps) => {
  const [text, setText] = useState("");
  const [address, setAddress] = useState("");
  const { data: coordinates } = useCoordinates(address);

  const { isLoaded } = useJsApiLoader({
    googleMapsApiKey: import.meta.env.VITE_GOOGLE_API_KEY ?? "",
    id: "google-maps-script",
  });

  // Search the address once the user stops typing
  useEffect(() => {
    const timeout = setTimeout(() => setAddress(text.trim()), 800);
    return () => clearTimeout(timeout);
  }, [text]);

  const lat = coordinates?.lat ?? 0;
  const lng = coordinates?.lng ?? 0;
  useEffect(() => {
    onChange(address, lat, lng);
  }, [onChange, address, lat, lng]);

  const center = coordinates ?? WARSAW;

  return (
    <AdInfoRow label="Location:">
      <div className="flex flex-col gap-4 ">
        <Input
          name="address"
          placeholder="Address"
          value={text}
          onChange={(event) => setText(event.target.value)}
        />
        {hasError ? <FieldError error="Address not supported" /> : null}
        {isLoaded ? (
          <GoogleMap
            mapContainerStyle={mapContainerStyle}
            zoom={15}
            center={center}
            options={{ disableDefaultUI: true }}
          >
            {coordinates ? <MarkerF position={center} /> : null}
          </GoogleMap>
        ) : null}
      </div>
    </AdInfoRow>
  );
};
