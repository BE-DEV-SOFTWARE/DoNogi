import { UserData, UserUpdate } from "@/api/types";
import { Button } from "@/components/Button/Button";
import { CopyText } from "@/components/CopyText/CopyText";
import { TableCell, TableRow } from "@/components/Table/Table";
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuTrigger,
} from "@/components/ui/dropdown-menu";
import { DotsVerticalIcon } from "@radix-ui/react-icons";

interface UsersTableRowProps {
  user: UserData;
  disabled: boolean;
  onUpdate: (user: UserUpdate) => void;
  onDelete: () => void;
}

const ROLES: UserData["role"][] = ["user", "moderator", "admin"];

export const UsersTableRow = ({
  user,
  disabled,
  onUpdate,
  onDelete,
}: UsersTableRowProps) => {
  return (
    <TableRow className="relative">
      <TableCell className="w-full pr-12 lg:w-auto lg:pr-3">
        <div className="font-semibold">
          {user.username}
          {user.banned ? <span className="text-red-600"> (banned)</span> : null}
        </div>
        <CopyText text={user.id} title="Copy id" className="text-xs" />
      </TableCell>
      <TableCell className="w-full lg:w-auto">
        <CopyText text={user.email} title="Copy email" />
      </TableCell>
      <TableCell>
        <select
          aria-label={`Role of ${user.username}`}
          className="h-10 rounded-md border bg-white px-2 text-sm lg:h-8"
          value={user.role}
          disabled={disabled}
          onChange={(event) =>
            onUpdate({ role: event.target.value as UserData["role"] })
          }
        >
          {ROLES.map((role) => (
            <option key={role}>{role}</option>
          ))}
        </select>
      </TableCell>
      {/* On phones the menu sits in the top right corner of the card */}
      <TableCell className="absolute top-2 right-2 lg:static lg:w-12 lg:text-right">
        <DropdownMenu>
          <DropdownMenuTrigger asChild>
            <Button
              variant="ghost"
              className="w-11 px-0 lg:h-8 lg:w-8"
              disabled={disabled}
              aria-label={`Actions for ${user.username}`}
            >
              <DotsVerticalIcon className="size-4" />
            </Button>
          </DropdownMenuTrigger>
          <DropdownMenuContent align="end" className="bg-white">
            <DropdownMenuItem
              className="py-3 lg:py-1.5"
              onSelect={() => onUpdate({ banned: !user.banned })}
            >
              {user.banned ? "Unban" : "Ban"}
            </DropdownMenuItem>
            <DropdownMenuItem
              className="py-3 text-red-600 focus:text-red-600 lg:py-1.5"
              onSelect={onDelete}
            >
              Delete
            </DropdownMenuItem>
          </DropdownMenuContent>
        </DropdownMenu>
      </TableCell>
    </TableRow>
  );
};
