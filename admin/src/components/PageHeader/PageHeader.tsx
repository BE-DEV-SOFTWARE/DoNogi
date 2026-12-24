import { PropsWithChildren } from "react";

export const PageHeader = ({ children }: PropsWithChildren) => {
  return (
    <h1 className="font-semibold text-[--brown-dark] text-4xl">{children}</h1>
  );
};
