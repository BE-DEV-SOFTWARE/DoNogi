import { TableHead, TableHeader, TableRow } from "@/components/Table/Table";

export const UsersTableHeader = () => {
  return (
    <TableHeader>
      <TableRow>
        <TableHead>User name</TableHead>
        <TableHead>E-mail</TableHead>
        <TableHead>Role</TableHead>
        <TableHead>
          <span className="sr-only">Actions</span>
        </TableHead>
      </TableRow>
    </TableHeader>
  );
};
