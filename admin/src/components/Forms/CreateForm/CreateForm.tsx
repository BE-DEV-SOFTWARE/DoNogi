import { AdInfoRow } from "@/components/AdInfoRow/AdInfoRow";
import {
  Card,
  CardContent,
  CardHeader,
  CardTitle,
} from "@/components/Card/Card";
import * as yup from "yup";

import { Label } from "@/components/Label/Label";
import { RadioGroup, RadioGroupItem } from "@/components/RadioGroup/RadioGroup";
import { Separator } from "@/components/Separator/Separator";
import { Input } from "@/components/ui/input";
import { AdType, PetBreed, PetGender, PetType } from "@/helpers/enums";
import { useFormik } from "formik";

import { DescriptionSection } from "@/components/Forms/components/DescriptionSection/DescriptionSection";
import { FieldError } from "@/components/Forms/components/FieldError/FieldError";
import { PetProfileSection } from "@/components/Forms/components/PetProfileSection/PetProfileSection";
import { AdFormValues } from "@/components/Forms/types/AdForm.types";
import { AddressSection } from "./AddressSection/AddressSection";
import { FileInputMulti } from "./FileInputMulti/FileInputMulti";
import {
  COORDINATES_LAT_RANGE,
  COORDINATES_LNG_RANGE,
  MAX_PICTURES,
} from "@/helpers/consts";
import styles from "./CreateForm.module.css";
import { cn } from "@/utils";
import { ButtonSection } from "@/components/Forms/components/ButtonSection/ButtonSection";
import { useCallback } from "react";

const validationSchema = yup.object({
  adType: yup.string().required(),
  petType: yup.string().required(),
  gender: yup.string().required(),
  colors: yup.array().of(yup.string()).required().min(1),
  petSize: yup.string().required(),
  breed: yup.string().required(),
  date: yup.date(),
  address: yup.string().required(),
  lat: yup
    .number()
    .min(COORDINATES_LAT_RANGE.min)
    .max(COORDINATES_LAT_RANGE.max),
  lng: yup
    .number()
    .min(COORDINATES_LNG_RANGE.min)
    .max(COORDINATES_LNG_RANGE.max),
  description: yup.string().max(1000),
  externalAdLink: yup.string().nullable(),
  file: yup.array().of(yup.mixed()).min(1).required(),
});

export const CreateForm = ({
  onFormSubmit,
  isLoading,
  setIsOpen,
}: {
  onFormSubmit: (values: AdFormValues) => void;
  isLoading: boolean;
  setIsOpen: (isOpen: boolean) => void;
}) => {
  const formik = useFormik<AdFormValues>({
    initialValues: {
      gender: PetGender.Unkown,
      breed: PetBreed.NoBreed,
      petType: PetType.Dog,
      colors: [],
      petSize: "",
      lat: 0,
      lng: 0,
      adType: AdType.FoundAPet,
      date: new Date().toISOString(),
      description: "",
      address: "",
      externalAdLink: "",
      file: [],
    },
    validateOnChange: false,
    validationSchema,
    onSubmit: async (values) => {
      onFormSubmit(values);
    },
  });

  const { setValues } = formik;
  const setAddress = useCallback(
    (address: string, lat: number, lng: number) => {
      setValues((values) => ({ ...values, address, lat, lng }));
    },
    [setValues],
  );

  return (
    <Card className="rounded-t-xl border border-solid border-white bg-white shadow-lg">
      <CardHeader className="mb-2 rounded-t-xl bg-cyan-100 px-4 py-3">
        <CardTitle className="text-base text-cyan-800">Create New Ad</CardTitle>
      </CardHeader>
      <CardContent className="px-4 pb-4">
        <form
          className="grid grid-cols-1 gap-x-6 gap-y-3 md:grid-cols-2"
          onSubmit={formik.handleSubmit}
        >
          <div>
            <div className="grid gap-2 pt-2 text-sm">
              <div className="grid grid-cols-[6.5rem_minmax(0,1fr)] items-center gap-2">
                <div className="text-xs font-semibold uppercase tracking-wider text-[#9D3C27]">
                  Looking for:
                </div>
                <div>
                  {formik.errors.adType ? (
                    <FieldError error={formik.errors.adType} />
                  ) : null}
                  <RadioGroup
                    onValueChange={(val) => formik.setFieldValue("adType", val)}
                    value={formik.values.adType}
                    className={cn("flex gap-8", styles.radioGradient)}
                  >
                    <div className="flex items-center space-x-2">
                      <RadioGroupItem value={AdType.FoundAPet} id="r1" />
                      <Label htmlFor="r1">Owner</Label>
                    </div>
                    <div className="flex items-center space-x-2">
                      <RadioGroupItem value={AdType.LostMyPet} id="r2" />
                      <Label htmlFor="r2">Pet</Label>
                    </div>
                  </RadioGroup>
                </div>
              </div>
              <Separator />
            </div>
            <AdInfoRow label="Photos:">
              <FileInputMulti
                files={formik.values.file}
                max={MAX_PICTURES}
                onFileSelect={(files) => formik.setFieldValue("file", files)}
                error={formik.errors.file as string | undefined}
              />
            </AdInfoRow>
            <AddressSection
              onChange={setAddress}
              hasError={Boolean(formik.errors.lat || formik.errors.lng)}
            />
          </div>
          <div className="flex min-w-0 flex-col gap-3">
            <PetProfileSection
              values={formik.values}
              errors={formik.errors}
              setValue={formik.setFieldValue}
            />
            <DescriptionSection
              onChange={formik.handleChange}
              value={formik.values.description}
              errors={formik.errors}
            />
            <AdInfoRow label="External Link:">
              <div>
                <Input
                  onChange={(e) => {
                    formik.setFieldValue("externalAdLink", e.target.value);
                  }}
                  value={formik.values.externalAdLink}
                  placeholder="External ad link"
                />
              </div>
            </AdInfoRow>
            <ButtonSection
              setIsOpen={setIsOpen}
              isDiabled={isLoading || formik.values.file.length === 0}
            />
          </div>
        </form>
      </CardContent>
    </Card>
  );
};
