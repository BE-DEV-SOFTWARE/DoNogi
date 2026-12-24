import { useUpdateAd } from "@/api/apiHooks/useUpdateAd";
import { AdDTO } from "@/api/requests/types/get.types";
import { AdInfoRow } from "@/components/AdInfoRow/AdInfoRow";
import {
  Card,
  CardContent,
  CardHeader,
  CardTitle,
} from "@/components/Card/Card";
import * as yup from "yup";
import { useFormik } from "formik";
import { AdInfoSection } from "./AdInfoSection/AdInfoSection";
import { AdminInfoSection } from "./AdminInfoSection/AdminInfoSection";
import { ButtonSection } from "./ButtonSection/ButtonSection";
import { DescriptionSection } from "@/components/Forms/components/DescriptionSection/DescriptionSection";
import { PetProfileSection } from "@/components/Forms/components/PetProfileSection/PetProfileSection";
import { ImageSection } from "./ImageSection/ImageSection";
import { AdFormValues } from "@/components/Forms/types/AdForm.types";
import { FileInputMulti } from "../CreateForm/FileInputMulti/FileInputMulti";
import { useAdPhotos } from "@/api/apiHooks/useAddPhotos";

const validationSchema = yup.object({
  adType: yup.string().required(),
  petType: yup.string().required(),
  gender: yup.string().required(),
  colors: yup.array().of(yup.string()).required().min(1),
  petSize: yup.string().required(),
  breed: yup.string().required(),
  date: yup.date(),
  description: yup.string().min(6).max(1000),
  externalAdLink: yup.string().nullable(),
});

type EditAdFormProps = AdDTO & {
  setIsOpen: (isOpen: boolean) => void;
};
export const EditAdForm = (props: EditAdFormProps) => {
  const { id, coordinates, pictures, adType, address } = props;

  const { mutateAsync, isPending } = useUpdateAd();
  const { adImgMutation, isAdImgPending } = useAdPhotos();

  const handleSubmit = async (adData: AdFormValues) => {
    const { lat, lng, file, ...rest } = adData;
    await mutateAsync({
      adId: id,
      ad: {
        ...rest,
        coordinates: {
          lat: lat,
          lng: lng,
        },
      },
    });
    await adImgMutation({ id: id, file: file });
    props.setIsOpen(false);
  };

  const formik = useFormik<AdFormValues>({
    initialValues: {
      ...props,
      lat: coordinates.lat,
      lng: coordinates.lng,
      file: pictures.map((item) => new File([item], item)),
    },
    validationSchema: validationSchema,
    onSubmit: handleSubmit,
  });

  const isFormPending = isPending || isAdImgPending;

  return (
    <Card className="rounded-t-xl border-white border border-solid  shadow-lg">
      <CardHeader className=" rounded-t-xl bg-cyan-100 mb-6">
        <CardTitle className="text-2xl text-cyan-800 ">#{id}</CardTitle>
      </CardHeader>
      <CardContent>
        <form
          className="grid grid-cols-[1fr_1fr] gap-8"
          onSubmit={formik.handleSubmit}
        >
          <div>
            <AdInfoSection
              adId={id}
              adType={adType}
              errors={formik.errors}
              setValue={formik.setFieldValue}
            />
            <AdInfoRow label="Photos:">
              <FileInputMulti
                onFileSelect={(files) => {
                  formik.setFieldValue("file", files);
                }}
                errors={formik.errors}
              />
            </AdInfoRow>
            <ImageSection pictures={pictures} />
            <AdminInfoSection
              onChange={formik.setFieldValue}
              externalAdLink={formik.values.externalAdLink}
            />
          </div>
          <div className="flex flex-col gap-8">
            <PetProfileSection
              values={formik.values}
              setValue={formik.setFieldValue}
              errors={formik.errors}
            />
            <AdInfoRow label="Location:">
              <p>
                {coordinates.lat} - {coordinates.lng}
              </p>
              <p>{address}</p>
            </AdInfoRow>
            <DescriptionSection
              onChange={formik.handleChange}
              value={formik.values.description}
              errors={formik.errors}
            />
            <ButtonSection
              setIsOpen={props.setIsOpen}
              isDiabled={isFormPending}
            />
          </div>
        </form>
      </CardContent>
    </Card>
  );
};
