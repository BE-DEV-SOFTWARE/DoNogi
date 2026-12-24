import {
  Table as TableBase,
  TableBody as TableBodyBase,
  TableCell as TableCellBase,
  TableHead as TableHeadBase,
  TableHeader as TableHeaderBase,
  TableRow as TableRowBase,
} from "@/components/ui/table";
import { ReactNode } from "react";

export const Table = ({ children }: { children: ReactNode }) => (
  <TableBase>{children}</TableBase>
);
export const TableHeader = ({ children }: { children: ReactNode }) => (
  <TableHeaderBase>{children}</TableHeaderBase>
);
export const TableRow = ({
  children,
  className,
}: {
  children: ReactNode;
  className?: string;
}) => (
  <TableRowBase className={"h-16" + " " + className}>{children}</TableRowBase>
);
export const TableHead = ({ children }: { children: ReactNode }) => (
  <TableHeadBase className="font-bold text-lg text-[--brown-dark]">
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
  <TableCellBase className={"text-[--pale-grey]" + " " + className}>
    {children}
  </TableCellBase>
);
