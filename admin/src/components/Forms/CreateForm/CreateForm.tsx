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
import { COORDINATES_LAT_RANGE, COORDINATES_LNG_RANGE } from "@/helpers/consts";
import styles from "./CreateForm.module.scss";
import { cn } from "@/utils";
import { ButtonSection } from "./ButtonSection/ButtonSection";

const validationSchema = yup.object({
  adType: yup.string().required(),
  petType: yup.string().required(),
  gender: yup.string().required(),
  colors: yup.array().of(yup.string()).required().min(1),
  petSize: yup.string().required(),
  breed: yup.string().required(),
  date: yup.date(),
  address: yup.string().required(),
  lat: yup.number().test({
    name: "is-in-range",
    skipAbsent: true,
    test(value, ctx) {
      if (value) {
        if (
          COORDINATES_LAT_RANGE.max < value ||
          value < COORDINATES_LAT_RANGE.min
        ) {
          return ctx.createError();
        }
      }
      return true;
    },
  }),
  lng: yup.number().test({
    name: "is-in-range",
    skipAbsent: true,
    test(value, ctx) {
      if (value) {
        if (
          COORDINATES_LNG_RANGE.max < value ||
          value < COORDINATES_LNG_RANGE.min
        ) {
          return ctx.createError();
        }
      }
      return true;
    },
  }),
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

  return (
    <Card className="rounded-t-xl border-white border border-solid  shadow-lg">
      <CardHeader className=" rounded-t-xl bg-cyan-100 mb-6">
        <CardTitle className="text-2xl text-cyan-800 ">Create New Ad</CardTitle>
      </CardHeader>
      <CardContent>
        <form
          className="grid grid-cols-[1fr_1fr] gap-8"
          onSubmit={formik.handleSubmit}
        >
          <div>
            <span className="grid grid-rows-2 gap-4">
              <div className="grid grid-cols-[1fr_1fr]">
                <div className="text-[#9D3C27] uppercase tracking-[0.5rem] ">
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
            </span>
            <AdInfoRow label="Photos:">
              <FileInputMulti
                onFileSelect={(files) => {
                  formik.setFieldValue("file", files);
                }}
                errors={formik.errors}
              />
            </AdInfoRow>
            <AddressSection
              values={formik.values}
              errors={formik.errors}
              setValue={formik.setFieldValue}
              validateField={formik.validateField}
            />
          </div>
          <div className="flex flex-col gap-8">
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
