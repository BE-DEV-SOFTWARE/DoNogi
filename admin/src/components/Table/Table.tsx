import {
  Table as TableBase,
  TableBody as TableBodyBase,
  TableCell as TableCellBase,
  TableHead as TableHeadBase,
  TableHeader as TableHeaderBase,
  TableRow as TableRowBase,
} from "@/components/ui/table";
import { cn } from "@/utils";
import { ReactNode } from "react";

export const Table = ({ children }: { children: ReactNode }) => (
  <TableBase>{children}</TableBase>
);
export const TableHeader = ({ children }: { children: ReactNode }) => (
  <TableHeaderBase className="hidden lg:table-header-group">
    {children}
  </TableHeaderBase>
);
export const TableRow = ({
  children,
  className,
}: {
  children: ReactNode;
  className?: string;
}) => (
  <TableRowBase
    className={cn(
      "flex flex-wrap items-center gap-x-3 gap-y-2 p-3 lg:table-row lg:h-12 lg:p-0",
      className,
    )}
  >
    {children}
  </TableRowBase>
);
export const TableHead = ({ children }: { children: ReactNode }) => (
  <TableHeadBase className="px-3 text-sm font-semibold text-(--brown-dark)">
    {children}
  </TableHeadBase>
);
export const TableBody = ({ children }: { children: ReactNode }) => (
  <TableBodyBase>{children}</TableBodyBase>
);
export const TableCell = ({
  children,
  className,
}: {
  children: ReactNode;
  className?: string;
}) => (
  <TableCellBase
    className={cn("p-0 text-(--pale-grey) lg:px-3 lg:py-1.5", className)}
  >
    {children}
  </TableCellBase>
);
