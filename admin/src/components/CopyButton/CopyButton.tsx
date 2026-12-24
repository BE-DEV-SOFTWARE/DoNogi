import { Button } from "@/components/Button/Button";
import { toast } from "react-toastify";

export const CopyButton = ({
  label,
  textToCopy,
}: {
  label: string;
  textToCopy: string;
}) => {
  return (
    <Button
      className="bg-gray-100 hover:bg-gray-200 text-black w-25 h-15"
      onClick={() => {
        navigator.clipboard
          .writeText(textToCopy)
          .then(() => toast.success("Copied!"));
      }}
    >
      {label}
    </Button>
  );
};
