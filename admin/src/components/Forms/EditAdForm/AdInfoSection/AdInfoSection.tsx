import { AdInfoRow } from "@/components/AdInfoRow/AdInfoRow";
import { Label } from "@/components/Label/Label";
import { RadioGroup, RadioGroupItem } from "@/components/RadioGroup/RadioGroup";
import { Separator } from "@/components/Separator/Separator";
import { AdType } from "@/helpers/enums";
import { FormikErrors } from "formik";
import { FieldError } from "@/components/Forms/components/FieldError/FieldError";
import { AdFormValues } from "@/components/Forms/types/AdForm.types";
import styles from "./AdInfoSection.module.css";
import { cn } from "@/utils";

interface AdInfoSectionProps {
  adId: string;
  authorEmail?: string;
  adType: AdType;
  errors?: FormikErrors<AdFormValues>;
  setValue?: (
    field: string,
    value?: string | string[],
  ) => Promise<void> | Promise<FormikErrors<AdFormValues>>;
}

export const AdInfoSection = ({
  adId,
  authorEmail,
  adType,
  errors,
  setValue,
}: AdInfoSectionProps) => {
  return (
    <>
      <AdInfoRow label="ad id:">
        <p>{adId}</p>
      </AdInfoRow>
      <AdInfoRow label="posted by:">
        <p className={styles.textGradient}>{authorEmail || "MISSING"}</p>
      </AdInfoRow>
      <span className="grid grid-rows-2 gap-4">
        <div className="grid grid-cols-[1fr_1fr]">
          <div className="text-[#9D3C27] uppercase tracking-[0.5rem] ">
            Looking for:
          </div>
          <div>
            {errors?.adType ? <FieldError error={errors.adType} /> : null}
            <RadioGroup
              onValueChange={(val) => setValue && setValue("adType", val)}
              defaultValue={adType}
              className={cn("flex gap-8", styles.radioGradient)}
            >
              <div className="flex items-center space-x-2">
                <RadioGroupItem value="foundAPet" id="r1" />
                <Label htmlFor="r1">Owner</Label>
              </div>
              <div className="flex items-center space-x-2">
                <RadioGroupItem className="" value="lostMyPet" id="r2" />
                <Label htmlFor="r2">Pet</Label>
              </div>
            </RadioGroup>
          </div>
        </div>
        <Separator />
      </span>
    </>
  );
};
