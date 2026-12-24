import { useUpdateAd } from "@/api/hooks";
import { AdDTO } from "@/api/types";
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
import { ButtonSection } from "@/components/Forms/components/ButtonSection/ButtonSection";
import { DescriptionSection } from "@/components/Forms/components/DescriptionSection/DescriptionSection";
import { PetProfileSection } from "@/components/Forms/components/PetProfileSection/PetProfileSection";
import { ImageSection } from "./ImageSection/ImageSection";
import { AdFormValues } from "@/components/Forms/types/AdForm.types";
import { FileInputMulti } from "../CreateForm/FileInputMulti/FileInputMulti";
import { MAX_PICTURES } from "@/helpers/consts";

const validationSchema = yup.object({
  adType: yup.string().required(),
  petType: yup.string().required(),
  gender: yup.string().required(),
  colors: yup.array().of(yup.string()).required().min(1),
  petSize: yup.string().required(),
  breed: yup.string().required(),
  date: yup.date(),
  description: yup.string().max(1000),
  externalAdLink: yup.string().nullable(),
});

type EditAdFormProps = AdDTO & {
  setIsOpen: (isOpen: boolean) => void;
};
export const EditAdForm = (props: EditAdFormProps) => {
  const { id, coordinates, pictures, adType } = props;
  const updateAd = useUpdateAd();

  const formik = useFormik<AdFormValues>({
    initialValues: {
      gender: props.gender,
      breed: props.breed,
      petType: props.petType,
      colors: props.colors,
      petSize: props.petSize,
      lat: coordinates.lat,
      lng: coordinates.lng,
      adType,
      date: props.date,
      description: props.description,
      address: props.address,
      externalAdLink: props.externalAdLink ?? "",
      file: [],
    },
    validationSchema,
    onSubmit: ({ lat, lng, file, ...ad }) =>
      updateAd.mutate(
        { id, ad: { ...ad, coordinates: { lat, lng } }, files: file },
        { onSuccess: () => props.setIsOpen(false) },
      ),
  });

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
              authorEmail={props.author?.email}
              adType={adType}
              errors={formik.errors}
              setValue={formik.setFieldValue}
            />
            <AdInfoRow label="Photos:">
              <FileInputMulti
                files={formik.values.file}
                max={MAX_PICTURES - pictures.length}
                onFileSelect={(files) => formik.setFieldValue("file", files)}
              />
            </AdInfoRow>
            <ImageSection adId={id} pictures={pictures} />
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
              <p>{props.address}</p>
            </AdInfoRow>
            <DescriptionSection
              onChange={formik.handleChange}
              value={formik.values.description}
              errors={formik.errors}
            />
            <ButtonSection
              setIsOpen={props.setIsOpen}
              isDiabled={updateAd.isPending}
            />
          </div>
        </form>
      </CardContent>
    </Card>
  );
};
