import { postUserLogin } from "@/api/requests/post";
import { LoginForm } from "@/components/Forms/LoginForm/LoginForm";
import { Loader } from "@/components/Loader/Loader";
import {
  AUTH_TOKEN_EXP_TIME_IN_MIN,
  REFRESH_TOKEN_EXP_TIME_IN_MIN,
} from "@/helpers/consts";
import { useState } from "react";
import { useIsAuthenticated, useSignIn } from "react-auth-kit";
import { Navigate } from "react-router-dom";

type LoginFormValues = {
  email: string;
  password: string;
};

export const LoginPage = () => {
  const signIn = useSignIn();
  const [isLoading, setIsLoading] = useState<boolean>(false);
  const isAuthenticated = useIsAuthenticated();

  const onSubmit = async (formValues: LoginFormValues) => {
    setIsLoading(true);
    try {
      const result = await postUserLogin(formValues);

      signIn({
        token: result.token,
        expiresIn: AUTH_TOKEN_EXP_TIME_IN_MIN,
        tokenType: "Bearer",
        authState: { email: formValues.email },
        refreshToken: result.refreshToken,
        refreshTokenExpireIn: REFRESH_TOKEN_EXP_TIME_IN_MIN,
      });
    } catch (err) {
      setIsLoading(false);
      console.error(err);
    }
  };

  return (
    <div className="min-h-screen min-w-screen flex flex-col justify-center items-center bg-[--main-orange]">
      {isAuthenticated() ? (
        <Navigate to={"/users"} />
      ) : isLoading ? (
        <Loader />
      ) : (
        <LoginForm onFormSubmit={onSubmit} />
      )}
    </div>
  );
};
