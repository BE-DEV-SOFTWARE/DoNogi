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
      className="bg-[--main-gray] hover:bg-gray-200 text-black w-[6.25rem] h-[3.75rem]"
      onClick={() => {
        toast.success("Copied!", {
          position: "bottom-right",
          autoClose: 3000,
          hideProgressBar: false,
          closeOnClick: true,
          pauseOnHover: true,
          draggable: true,
          progress: undefined,
        });

        navigator.clipboard.writeText(textToCopy);
      }}
    >
      {label}
    </Button>
  );
};
