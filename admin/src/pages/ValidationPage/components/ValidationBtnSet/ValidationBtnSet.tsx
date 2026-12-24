import { AdDTO } from "@/api/types";
import { Button } from "@/components/ui/button.tsx";
import { EditAdModal } from "@/pages/AdsTablePage/components/EditAdModal/EditAdModal";

interface ValidationBtnSetProps {
  onRefuseClick: () => void;
  onAcceptClick: () => void;
  disabled: boolean;
  adData: AdDTO;
}

export const ValidationBtnSet = ({
  onAcceptClick,
  onRefuseClick,
  disabled,
  adData,
}: ValidationBtnSetProps) => {
  return (
    <div className="grid w-full grid-cols-3 gap-2 md:flex md:justify-end">
      <Button
        disabled={disabled}
        onClick={onAcceptClick}
        variant="ghost"
        className="gap-2 bg-green-400 text-green-900 hover:bg-green-300"
      >
        <img src="/check-regular.svg" alt="" className="size-4" />
        Accept
      </Button>
      <Button
        disabled={disabled}
        onClick={onRefuseClick}
        variant="destructive"
        className="gap-2 bg-red-400 text-red-900"
      >
        <img src="/xmark-regular.svg" alt="" className="size-4" />
        Refuse
      </Button>
      <EditAdModal {...adData} />
    </div>
  );
};
