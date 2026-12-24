import { TableHead, TableHeader, TableRow } from "@/components/Table/Table";

export const UsersTableHeader = () => {
  return (
    <TableHeader>
      <TableRow>
        <TableHead>User name</TableHead>
        <TableHead>E-mail</TableHead>
        <TableHead>Role</TableHead>
        <TableHead>Options</TableHead>
      </TableRow>
    </TableHeader>
  );
};
