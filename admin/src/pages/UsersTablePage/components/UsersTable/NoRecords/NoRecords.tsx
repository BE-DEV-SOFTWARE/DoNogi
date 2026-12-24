interface NoRecordsProps {
  isListLoading: boolean;
}

export const NoRecords = ({ isListLoading }: NoRecordsProps) => {
  return !isListLoading ? (
    <tr>
      <td colSpan={5} className="p-10 text-xl text-(--brown-dark)">
        NO RECORDS FOUND
      </td>
    </tr>
  ) : null;
};
