import { useInfiniteQuery } from "@tanstack/react-query";
import { useAuthHeader } from "react-auth-kit";
import { getUsersList } from "../requests/get";
import { UserData } from "../requests/types/get.types";

export const useUsersList = () => {
  const getAuthHeader = useAuthHeader();

  const { data, hasNextPage, isFetching, fetchNextPage } = useInfiniteQuery({
    queryKey: ["usersList"],
    queryFn: ({ pageParam }) => getUsersList(pageParam, getAuthHeader()),
    initialPageParam: 1,
    getNextPageParam: (lastPage, _allPages, lastPageParam) => {
      if (lastPage.hasNextPage) {
        return lastPageParam + 1;
      }
      return null;
    },
  });

  const mappedUsers = data?.pages.reduce(
    (acc: UserData[], usersDto) => [...acc, ...usersDto.data],
    [],
  );

  return {
    data: mappedUsers,
    hasNextPage,
    isLoading: isFetching,
    fetchNextPage,
  };
};
