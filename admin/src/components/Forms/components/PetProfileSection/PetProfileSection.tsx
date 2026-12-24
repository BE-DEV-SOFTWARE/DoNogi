import { Button } from "@/components/Button/Button";
import { DatePicker } from "@/components/DatePicker/DatePicker";
import {
  Select,
  SelectContent,
  SelectGroup,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/components/Select/Select";
import {
  DropdownMenu,
  DropdownMenuCheckboxItem,
  DropdownMenuContent,
  DropdownMenuSeparator,
  DropdownMenuTrigger,
} from "@/components/ui/dropdown-menu";
import { REGEXP_FIND_CAPITALIZED_LETTER } from "@/helpers/consts";
import {
  PetBreed,
  PetColor,
  PetGender,
  PetSize,
  PetType,
} from "@/helpers/enums";
import { FormikErrors } from "formik";
import { useEffect, useState } from "react";
import "./PetProfileSection.module.scss";
import { FieldError } from "@/components/Forms/components/FieldError/FieldError";
import { AdFormValues } from "@/components/Forms/types/AdForm.types";

interface PetProfileSectionProps {
  setValue?: (
    field: string,
    value?: string | string[],
  ) => Promise<void> | Promise<FormikErrors<AdFormValues>>;
  values?: AdFormValues;
  errors?: FormikErrors<AdFormValues>;
}

export const PetProfileSection = ({
  setValue,
  values,
  errors,
}: PetProfileSectionProps) => {
  const [colors, setColors] = useState<PetColor[]>([]);
  const onCheckedChange = (type: PetColor) => {
    if (values?.colors && setValue) {
      if (!values?.colors.includes(type)) {
        setValue("colors", [...values.colors, type]);
      } else {
        setValue(
          "colors",
          values.colors.filter((color) => color !== type),
        );
      }
    }
  };

  const setBreedValue = (val: string) => {
    if (setValue) {
      if (
        values?.petType === PetType.Other ||
        values?.petType === PetType.Parrot
      ) {
        setValue("breed", PetBreed.NoBreed);
      } else {
        setValue("breed", val);
      }
    }
  };

  useEffect(() => {
    if (setValue) {
      if (
        values?.petType === PetType.Parrot ||
        values?.petType === PetType.Other
      ) {
        setValue("breed", PetBreed.NoBreed);
      }
    }
  }, [setValue, values?.petType]);

  useEffect(() => {
    if (values) {
      setColors(values.colors);
    }
  }, [values]);

  return (
    <>
      <div className="text-[#9D3C27] uppercase tracking-[0.5rem] ">
        Pet profile:
      </div>

      <div className="grid grid-cols-[1fr_1fr] gap-4">
        <div>
          {errors?.petType ? <FieldError error={errors.petType} /> : null}
          <Select
            value={values?.petType}
            onValueChange={(val) => setValue && setValue("petType", val)}
          >
            <SelectTrigger className="h-[3.5rem]">
              <SelectValue placeholder="Choose pet's type" />
            </SelectTrigger>
            <SelectContent>
              <SelectGroup>
                {Object.values(PetType).map((type) => (
                  <SelectItem key={type} value={type}>
                    {type}
                  </SelectItem>
                ))}
              </SelectGroup>
            </SelectContent>
          </Select>
        </div>
        <div>
          {errors?.gender ? <FieldError error={errors.gender} /> : null}
          <Select
            value={values?.gender}
            onValueChange={(val) => setValue && setValue("gender", val)}
          >
            <SelectTrigger className="h-[3.5rem]">
              <SelectValue placeholder="Choose pet's gender" />
            </SelectTrigger>
            <SelectContent>
              <SelectGroup>
                {Object.values(PetGender).map((type) => (
                  <SelectItem key={type} value={type}>
                    {type}
                  </SelectItem>
                ))}
              </SelectGroup>
            </SelectContent>
          </Select>
        </div>
        <div className="min-w-full">
          {errors?.colors ? <FieldError error={errors.colors} /> : null}
          <DropdownMenu>
            <DropdownMenuTrigger asChild>
              <Button className="h-[3.5rem] w-full" variant="outline">
                {colors.length ? (
                  colors.join(" ")
                ) : (
                  <span>Choose pet’s colors</span>
                )}
              </Button>
            </DropdownMenuTrigger>
            <DropdownMenuContent className="w-56">
              <DropdownMenuSeparator />
              {Object.values(PetColor).map((type) => (
                <DropdownMenuCheckboxItem
                  key={type}
                  checked={colors.includes(type)}
                  onCheckedChange={() => onCheckedChange(type)}
                >
                  {type}
                </DropdownMenuCheckboxItem>
              ))}
            </DropdownMenuContent>
          </DropdownMenu>
        </div>
        <div>
          {errors?.petSize ? <FieldError error={errors.petSize} /> : null}
          <Select
            value={values?.petSize}
            onValueChange={(val) => setValue && setValue("petSize", val)}
          >
            <SelectTrigger className="h-[3.5rem]">
              <SelectValue placeholder="Choose pet's size" />
            </SelectTrigger>
            <SelectContent>
              <SelectGroup>
                {Object.values(PetSize).map((type) => (
                  <SelectItem key={type} value={type}>
                    {type}
                  </SelectItem>
                ))}
              </SelectGroup>
            </SelectContent>
          </Select>
        </div>
        <div>
          {errors?.breed ? <FieldError error={errors.breed} /> : null}
          <Select
            disabled={
              values?.petType === PetType.Parrot ||
              values?.petType === PetType.Other
            }
            onValueChange={(val) => setBreedValue(val)}
            value={values?.breed}
          >
            <SelectTrigger className="h-[3.5rem]">
              <SelectValue placeholder="Choose pet's breed" />
            </SelectTrigger>
            <SelectContent>
              <SelectGroup>
                {Object.values(PetBreed)
                  .filter(
                    (item) =>
                      item.includes(values?.petType || PetBreed.NoBreed) ||
                      item == PetBreed.NoBreed,
                  )
                  .map((type) => (
                    <SelectItem className="capitalize" key={type} value={type}>
                      {type
                        ?.match(REGEXP_FIND_CAPITALIZED_LETTER)
                        ?.slice(0, -1)
                        .join(" ") || "NO DATA"}
                    </SelectItem>
                  ))}
              </SelectGroup>
            </SelectContent>
          </Select>
        </div>
        <div className="min-w-full">
          {errors?.date ? <FieldError error={errors.date} /> : null}
          <DatePicker
            onChange={(date) =>
              setValue && setValue("date", date?.toISOString())
            }
            value={values?.date ? new Date(values.date) : new Date()}
          />
        </div>
      </div>
    </>
  );
};
