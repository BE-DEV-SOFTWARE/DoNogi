import { requestCode, verifyCode } from "@/api/requests";
import { setSession } from "@/auth/session";
import { useSession } from "@/auth/useSession";
import { Button } from "@/components/Button/Button";
import { Card, CardContent } from "@/components/Card/Card";
import { FieldError } from "@/components/Forms/components/FieldError/FieldError";
import { Input } from "@/components/Input/Input";
import { Label } from "@/components/Label/Label";
import { useMutation } from "@tanstack/react-query";
import { FormEvent, useState } from "react";
import { Navigate } from "react-router-dom";

export const LoginPage = () => {
  const session = useSession();
  const [email, setEmail] = useState("");
  const [code, setCode] = useState("");
  const [isRefused, setIsRefused] = useState(false);

  const request = useMutation({ mutationFn: () => requestCode(email) });
  const verify = useMutation({
    mutationFn: () => verifyCode(email, code),
    onSuccess: (newSession) => {
      if (newSession.user.role === "user") {
        setIsRefused(true);
      } else {
        setSession(newSession);
      }
    },
    onError: () => setCode(""),
  });

  if (session) {
    return <Navigate to="/" replace />;
  }

  const isCodeStep = request.isSuccess;
  const isPending = request.isPending || verify.isPending;

  const onSubmit = (event: FormEvent) => {
    event.preventDefault();
    if (isCodeStep) {
      setIsRefused(false);
      verify.mutate();
    } else {
      request.mutate();
    }
  };

  const changeEmail = () => {
    setCode("");
    setIsRefused(false);
    request.reset();
  };

  return (
    <div className="min-h-dvh flex flex-col items-center justify-center bg-(--main-orange) p-4">
      <Card className="w-full max-w-sm rounded-3xl shadow-xl">
        <CardContent className="flex flex-col place-items-center p-6">
          <img src="/Logo.webp" alt="DoNogi" className="w-44" />
          <form className="flex flex-col w-full" onSubmit={onSubmit}>
            {isCodeStep ? (
              <>
                <Label className="mt-6" htmlFor="code">
                  Code sent to {email}
                </Label>
                <Input
                  key="code"
                  id="code"
                  inputMode="numeric"
                  autoComplete="one-time-code"
                  pattern="\d{6}"
                  title="6 digits"
                  maxLength={6}
                  placeholder="6 digit code"
                  required
                  autoFocus
                  value={code}
                  onChange={(e) => setCode(e.target.value.replace(/\D/g, ""))}
                  className="mt-2"
                />
                {isRefused ? (
                  <FieldError error="This account is not a moderator" />
                ) : null}
              </>
            ) : (
              <>
                <Label className="mt-6" htmlFor="email">
                  Email
                </Label>
                <Input
                  key="email"
                  id="email"
                  type="email"
                  autoComplete="email"
                  placeholder="Email address"
                  required
                  value={email}
                  onChange={(e) => setEmail(e.target.value.trim())}
                  className="mt-2"
                />
              </>
            )}
            <Button
              className="mt-6 h-11 w-full rounded-full bg-linear-to-tr from-[#9d3c27] from-30% to-[#e28800] to-80% font-semibold md:h-10"
              type="submit"
              disabled={isPending}
            >
              {isCodeStep ? "Log in" : "Send me a code"}
            </Button>
            {isCodeStep ? (
              <Button
                type="button"
                variant="link"
                className="mt-4 text-(--brown-dark)"
                onClick={changeEmail}
              >
                Use another email
              </Button>
            ) : null}
          </form>
        </CardContent>
      </Card>
    </div>
  );
};
