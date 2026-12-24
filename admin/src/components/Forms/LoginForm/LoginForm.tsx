import { Button } from "@/components/Button/Button";
import { Card, CardContent } from "@/components/Card/Card";
import { Input } from "@/components/Input/Input";
import { Label } from "@/components/Label/Label";
import { useFormik } from "formik";
import * as yup from "yup";
import { FieldError } from "@/components/Forms/components/FieldError/FieldError";

const validationSchema = yup.object({
  email: yup.string().required("Email is required"),
  password: yup.string().required("Password is required"),
});

type LoginFormValues = {
  email: string;
  password: string;
};

interface LoginFormProps {
  onFormSubmit: (values: LoginFormValues) => void;
}

export const LoginForm = ({ onFormSubmit }: LoginFormProps) => {
  const formik = useFormik({
    initialValues: {
      email: "",
      password: "",
    },
    validationSchema: validationSchema,
    validateOnChange: false,
    onSubmit: (values) => {
      onFormSubmit(values);
    },
  });

  return (
    <Card className="shadow-xl w-[32.1875rem] rounded-[2.125rem]">
      <CardContent className="flex flex-col place-items-center p-10">
        <img src="/Logo.webp" />
        <form className="flex flex-col w-full" onSubmit={formik.handleSubmit}>
          <Label className="mt-8" htmlFor="email">
            Email
          </Label>
          <Input
            id="email"
            name="email"
            type="email"
            placeholder="Email address"
            onChange={formik.handleChange}
            value={formik.values.email}
            className="h-[3.5rem] mt-3"
          />
          {formik.errors.email ? (
            <FieldError error={formik.errors.email} />
          ) : null}
          <Label className="mt-8" htmlFor="password">
            Password
          </Label>
          <Input
            id="password"
            name="password"
            type="password"
            placeholder="Password"
            onChange={formik.handleChange}
            value={formik.values.password}
            className="h-[3.5rem] mt-3"
          />
          {formik.errors.password ? (
            <FieldError error={formik.errors.password} />
          ) : null}

          <Button
            className="text-[1.25rem] font-semibold bg-gradient-to-tr mt-8 from-[#9d3c27] from-30% to-[#e28800] to-80% h-[3.5rem] w-full rounded-full"
            type="submit"
          >
            Login
          </Button>
        </form>
      </CardContent>
    </Card>
  );
};
