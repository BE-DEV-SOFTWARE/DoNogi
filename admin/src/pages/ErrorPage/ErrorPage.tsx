import { Card, CardHeader, CardTitle, CardContent } from "@/components/ui/card";
import { Link } from "react-router-dom";

export const ErrorPage = () => {
  return (
    <div className="min-h-screen w-screen flex flex-col justify-center items-center bg-(--main-orange)">
      <Card className="rounded-t-xl border-white border border-solid shadow-lg w-1/3 m-16">
        <CardHeader className=" rounded-t-xl bg-(--pastel-red)">
          <CardTitle className="text-2xl text-(--brown-dark) text-center">
            An unexpected thing happend!
          </CardTitle>
        </CardHeader>
        <CardContent className="flex flex-col items-center gap-8">
          <div>
            <p className="text-2xl text-center p-6">
              An error occured! <br />
              <Link className="underline text-(--brown-dark)" to="/">
                Go back to main page.
              </Link>
            </p>
            <img src="/Logo.webp" className="scale-75" />
          </div>
        </CardContent>
      </Card>
    </div>
  );
};
