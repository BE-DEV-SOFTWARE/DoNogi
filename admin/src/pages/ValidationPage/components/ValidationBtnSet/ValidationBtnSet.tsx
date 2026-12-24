import { AdDTO } from "@/api/requests/types/get.types";
import { Button } from "@/components/ui/button.tsx";
import { EditAdModal } from "@/pages/AdsTablePage/components/EditAdModal/EditAdModal";
import styles from "./ValidationButtonSet.module.scss";
import { cn } from "@/utils";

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
    <div
      className={cn(
        "grid grid-cols-[21.5625rem_21.5625rem] grid-rows-2 gap-y-4",
        styles.buttonContainer,
      )}
    >
      <Button
        disabled={disabled}
        onClick={onAcceptClick}
        variant="ghost"
        className="right-0 bg-green-400 text-green-900 mx-2 w-[21.5625rem] h-[3.875rem] text-xl font-medium hover:bg-green-300"
      >
        <img src="/check-regular.svg" className="px-4" />
        Accept
      </Button>
      <Button
        disabled={disabled}
        onClick={onRefuseClick}
        variant="destructive"
        className=" bg-red-400 text-red-900 mx-2 w-[21.5625rem] h-[3.875rem]] text-xl font-medium"
      >
        <img src="/xmark-regular.svg" className="px-4" />
        Refuse
      </Button>
      <EditAdModal {...adData} />
    </div>
  );
};
