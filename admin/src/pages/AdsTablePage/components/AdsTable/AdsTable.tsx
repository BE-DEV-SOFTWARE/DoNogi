import { AdDTO } from "@/api/requests/types/get.types";
import { Table, TableBody } from "@/components/Table/Table";
import { NoRecords } from "@/pages/UsersTablePage/components/UsersTable/NoRecords/NoRecords";
import { AdsTableHeader } from "./AdsTableHeader/AdsTableHeader";
import { AdsTableRow } from "./AdsTableRow/AdsTableRow";

interface AdsTableProps {
  adsData?: AdDTO[];
  isLoading: boolean;
}

export const AdsTable = ({ adsData, isLoading }: AdsTableProps) => {
  return (
    <Table>
      <AdsTableHeader />
      <TableBody>
        {adsData?.length ? (
          adsData?.map((item, idx) => (
            <AdsTableRow key={idx + item.id} {...item} />
          ))
        ) : (
          <NoRecords isListLoading={isLoading} />
        )}
      </TableBody>
    </Table>
  );
};
