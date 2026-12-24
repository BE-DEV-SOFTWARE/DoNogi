interface NoRecordsProps {
  isListLoading: boolean;
}

export const NoRecords = ({ isListLoading }: NoRecordsProps) => {
  return !isListLoading ? (
    <p className="p-10 text-xl text-bold text-[--brown-dark]">
      NO RECORDS FOUND
    </p>
  ) : null;
};
