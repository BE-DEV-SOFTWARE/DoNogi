interface NoRecordsProps {
  isListLoading: boolean;
}

export const NoRecords = ({ isListLoading }: NoRecordsProps) => {
  return !isListLoading ? (
    <tr className="block lg:table-row">
      <td
        colSpan={5}
        className="block p-6 text-sm text-(--brown-dark) lg:table-cell"
      >
        NO RECORDS FOUND
      </td>
    </tr>
  ) : null;
};
