import { Card, CardHeader, CardTitle, CardContent } from "@/components/ui/card";
import { Link } from "react-router-dom";

export const ErrorPage = () => {
  return (
    <div className="min-h-dvh flex flex-col items-center justify-center p-4 bg-(--main-orange)">
      <Card className="rounded-t-xl border-white border border-solid shadow-lg w-full max-w-sm">
        <CardHeader className=" rounded-t-xl bg-(--pastel-red)">
          <CardTitle className="text-lg text-(--brown-dark) text-center">
            An unexpected thing happend!
          </CardTitle>
        </CardHeader>
        <CardContent className="flex flex-col items-center gap-8">
          <div>
            <p className="text-base text-center p-4">
              An error occured! <br />
              <Link className="underline text-(--brown-dark)" to="/">
                Go back to main page.
              </Link>
            </p>
            <img src="/Logo.webp" alt="DoNogi" className="mx-auto w-44" />
          </div>
        </CardContent>
      </Card>
    </div>
  );
};
