export const SearchInput = () => {
  return (
    <div className="w-[25.625rem] bg-white shadow-xl rounded-[50px] flex items-center">
      <img
        className="w-[1.125rem] h-[1.125rem] m-5"
        src="/magnifying-glass-regular.svg"
        alt="magnifying glass icon"
      />
      <input
        placeholder="Search..."
        type="text"
        className="w-full h-full rounded-r-full outline-none"
      />
    </div>
  );
};
