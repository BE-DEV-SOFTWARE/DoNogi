import { ReactNode } from "react";

export const Tag = ({ text }: { text: ReactNode }) => {
  return (
    <div className="text-center text-base text-white content-center">
      <div className="flex items-center justify-center rounded-full uppercase font-bold border border-solid bg-gradient-to-r from-[#9d3c27] to-[#e28800] border-white w-28 h-11">
        <p>{text}</p>
      </div>
    </div>
  );
};
