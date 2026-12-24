import { Separator } from "@/components/Separator/Separator";

export const AdInfoRow = ({
  children,
  label,
}: {
  children: React.ReactNode;
  label: string;
}) => {
  return (
    <span className="grid py-4 gap-4">
      <div className="grid grid-cols-[1fr_1fr]">
        <div className="text-[#9D3C27] uppercase tracking-[0.5rem] ">
          {label}
        </div>
        <div>{children}</div>
      </div>
      <Separator />
    </span>
  );
};
