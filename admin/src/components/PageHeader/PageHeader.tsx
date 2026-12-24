import { PropsWithChildren } from "react";

export const PageHeader = ({ children }: PropsWithChildren) => {
  return (
    <h1 className="text-xl font-semibold text-(--brown-dark) md:text-2xl">
      {children}
    </h1>
  );
};
