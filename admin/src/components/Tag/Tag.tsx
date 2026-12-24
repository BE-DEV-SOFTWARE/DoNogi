import { ReactNode } from "react";

export const Tag = ({ text }: { text: ReactNode }) => {
  return (
    <div className="inline-flex h-6 min-w-16 items-center justify-center rounded-full bg-linear-to-r from-[#9d3c27] to-[#e28800] px-3 text-xs font-semibold uppercase text-white">
      <p>{text}</p>
    </div>
  );
};
