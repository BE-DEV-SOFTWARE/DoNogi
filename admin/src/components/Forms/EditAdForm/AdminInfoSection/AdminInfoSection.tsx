import { Input } from "@/components/Input/Input";
import { FormikErrors } from "formik";
import { AdFormValues } from "@/components/Forms/types/AdForm.types";

interface AdminInfoSectionProps {
  externalAdLink: string;
  onChange: (
    field: string,
    value?: string | string[],
  ) => Promise<void> | Promise<FormikErrors<AdFormValues>>;
}

export const AdminInfoSection = ({
  externalAdLink,
  onChange,
}: AdminInfoSectionProps) => {
  return (
    <>
      <div className="text-[#9D3C27] uppercase tracking-[0.5rem] py-5">
        External links:
      </div>
      <Input
        className="h-[3.5rem]"
        placeholder="External link"
        defaultValue={externalAdLink}
        onChange={(val) => {
          onChange("externalAdLink", val.target.value);
        }}
      />
    </>
  );
};
