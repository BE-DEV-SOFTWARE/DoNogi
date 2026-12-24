import { Textarea } from "@/components/TextArea/TextArea";
import { FormikErrors } from "formik";
import { FieldError } from "@/components/Forms/components/FieldError/FieldError";
import { AdFormValues } from "@/components/Forms/types/AdForm.types";

interface DescriptionSectionProps {
  onChange?: (e: React.ChangeEvent<HTMLTextAreaElement>) => void;
  value?: string;
  errors?: FormikErrors<AdFormValues>;
}
export const DescriptionSection = ({
  onChange,
  value,
  errors,
}: DescriptionSectionProps) => {
  return (
    <>
      <div className="text-[#9D3C27] uppercase tracking-[0.5rem] ">
        Description:
      </div>
      <div>
        {errors?.description ? <FieldError error={errors.description} /> : null}
        <Textarea
          name={"description"}
          onChange={onChange}
          value={value}
          defaultValue=""
        />
      </div>
    </>
  );
};
