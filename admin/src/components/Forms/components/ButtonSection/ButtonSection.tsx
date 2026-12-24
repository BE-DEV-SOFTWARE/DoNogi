import { Button } from "@/components/Button/Button";
import { DialogClose } from "@/components/ui/dialog";

interface ButtonSectionProps {
  isDiabled?: boolean;
  setIsOpen: (isOpen: boolean) => void;
}

export const ButtonSection = ({ isDiabled, setIsOpen }: ButtonSectionProps) => {
  return (
    <div className="mt-2 grid w-full grid-cols-2 gap-2 md:flex md:justify-end">
      <DialogClose asChild>
        <Button
          onClick={() => {
            setIsOpen(false);
          }}
          variant="secondary"
          className="text-(--brown-dark) md:min-w-28"
        >
          Close
        </Button>
      </DialogClose>
      <Button
        variant="secondary"
        className="bg-linear-to-r from-[#9d3c27] to-[#e28800] text-white md:min-w-28"
        type="submit"
        disabled={isDiabled}
      >
        Save
      </Button>
    </div>
  );
};
