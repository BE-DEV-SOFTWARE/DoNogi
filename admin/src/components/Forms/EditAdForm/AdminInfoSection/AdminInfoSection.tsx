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
      <div className="py-2 text-xs font-semibold uppercase tracking-wider text-[#9D3C27]">
        External links:
      </div>
      <Input
        placeholder="External link"
        defaultValue={externalAdLink}
        onChange={(val) => {
          onChange("externalAdLink", val.target.value);
        }}
      />
    </>
  );
};
