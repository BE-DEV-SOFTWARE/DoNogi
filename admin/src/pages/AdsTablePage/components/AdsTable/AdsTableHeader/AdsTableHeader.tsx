import { TableHead, TableHeader, TableRow } from "@/components/Table/Table";

export const AdsTableHeader = () => {
  return (
    <TableHeader>
      <TableRow>
        <TableHead>ID:</TableHead>
        <TableHead>Posted by</TableHead>
        <TableHead>Validated by</TableHead>
        <TableHead>Looking for</TableHead>
        <TableHead>Options</TableHead>
      </TableRow>
    </TableHeader>
  );
};
