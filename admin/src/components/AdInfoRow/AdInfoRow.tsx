import { Separator } from "@/components/Separator/Separator";

export const AdInfoRow = ({
  children,
  label,
}: {
  children: React.ReactNode;
  label: string;
}) => {
  return (
    <div className="grid gap-2 pt-2 text-sm">
      <div className="grid grid-cols-[6.5rem_minmax(0,1fr)] items-baseline gap-2">
        <div className="text-xs font-semibold uppercase tracking-wider text-[#9D3C27]">
          {label}
        </div>
        <div className="min-w-0 break-words">{children}</div>
      </div>
      <Separator />
    </div>
  );
};
