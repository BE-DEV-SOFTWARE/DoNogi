import { Button } from "@/components/Button/Button";
import { CopyButton } from "@/components/CopyButton/CopyButton";
import { TableCell, TableRow } from "@/components/Table/Table";

interface UsersTableRowProps {
  id: string;
  username: string;
  email: string;
  onDeleteClick: (id: string) => void;
  isDeleting: boolean;
}

export const UsersTableRow = ({
  id,
  email,
  username,
  isDeleting,
  onDeleteClick,
}: UsersTableRowProps) => {
  return (
    <TableRow>
      <TableCell className="font-bold">{username || "MISSING_DATA"}</TableCell>
      <TableCell>{email || "MISSING_DATA"}</TableCell>
      <TableCell>{id || "MISSING_DATA"}</TableCell>
      <TableCell className="flex flex-row gap-3">
        <CopyButton label="Copy email" textToCopy={email} />
        <CopyButton label="Copy id" textToCopy={id} />
        <Button
          onClick={() => onDeleteClick(id)}
          className="bg-[--pastel-red] h-[3.75rem] w-[3.75rem] rounded-lg flex justify-center items-center hover:bg-[--pastel-red-accent]"
          disabled={isDeleting}
          variant={"destructive"}
        >
          <img src="/trash.svg" alt="icon represinting a trashcan" />
        </Button>
      </TableCell>
    </TableRow>
  );
};
