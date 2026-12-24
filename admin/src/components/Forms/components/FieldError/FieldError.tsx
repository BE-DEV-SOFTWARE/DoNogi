import { FormikErrors } from "formik";

interface FieldErrorProps {
  error: string | string[] | FormikErrors<File>[];
}

export const FieldError = ({ error }: FieldErrorProps) => {
  return (
    <p
      className="
        text-sm 
        font-medium
        text-red-600"
    >
      <>{error}</>
    </p>
  );
};
