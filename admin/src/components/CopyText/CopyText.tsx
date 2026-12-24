import { cn } from "@/utils";
import { CopyIcon } from "@radix-ui/react-icons";
import { toast } from "react-toastify";

export const CopyText = ({
  text,
  title,
  className,
  textClassName,
}: {
  text: string;
  title: string;
  className?: string;
  textClassName?: string;
}) => {
  return (
    <button
      type="button"
      title={title}
      className={cn(
        "group flex max-w-full cursor-pointer items-center gap-1.5 rounded-sm py-1 text-left hover:text-(--brown-dark) md:py-0",
        className,
      )}
      onClick={() => {
        navigator.clipboard
          .writeText(text)
          .then(() => toast.success("Copied!"));
      }}
    >
      <span
        className={cn("min-w-0 break-all group-hover:underline", textClassName)}
      >
        {text}
      </span>
      <CopyIcon aria-hidden className="size-3 shrink-0 opacity-50" />
    </button>
  );
};
