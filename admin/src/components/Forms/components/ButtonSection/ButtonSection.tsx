import { Button } from "@/components/Button/Button";
import { DialogClose } from "@/components/ui/dialog";

interface ButtonSectionProps {
  isDiabled?: boolean;
  setIsOpen: (isOpen: boolean) => void;
}

export const ButtonSection = ({ isDiabled, setIsOpen }: ButtonSectionProps) => {
  return (
    <div className="flex justify-between w-full gap-4 mt-8">
      <DialogClose asChild>
        <Button
          onClick={() => {
            setIsOpen(false);
          }}
          variant="secondary"
          className="mx-2 w-86.25 h-15.5 text-xl text-(--brown-dark) font-medium"
        >
          Close
        </Button>
      </DialogClose>
      <Button
        variant="secondary"
        className=" w-1/2 h-15.5 text-xl text-white bg-linear-to-r from-[#9d3c27] to-[#e28800]"
        type="submit"
        disabled={isDiabled}
      >
        Save
      </Button>
    </div>
  );
};
