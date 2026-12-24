import { useAuthHeader } from "react-auth-kit";
import {
  getAllAds,
  getUnverifiedAllAdsWithoutPets,
  getVerifiedAds,
  getVerifiedAdsWithFoundPets,
} from "../requests/get";

import { useInfiniteQuery } from "@tanstack/react-query";
import { AdDTO } from "../requests/types/get.types";

export enum ADS_TYPE {
  ALL,
  VERIFIED,
  UNVERIFIED_NO_PETS,
  VERIFIED_WITH_PETS,
}

const getRelevantAdsRequest = (type: ADS_TYPE) => {
  if (type === ADS_TYPE.ALL) {
    return getAllAds;
  }
  if (type === ADS_TYPE.VERIFIED) {
    return getVerifiedAds;
  }
  if (type === ADS_TYPE.VERIFIED_WITH_PETS) {
    return getVerifiedAdsWithFoundPets;
  }
  if (type === ADS_TYPE.UNVERIFIED_NO_PETS) {
    return getUnverifiedAllAdsWithoutPets;
  }
};

export const useAds = (type: ADS_TYPE) => {
  const getAuthHeader = useAuthHeader();

  const { data, hasNextPage, isLoading, isFetching, fetchNextPage } =
    useInfiniteQuery({
      queryKey: ["adsList"],
      queryFn: ({ pageParam }) =>
        getRelevantAdsRequest(type)!(pageParam, getAuthHeader()),
      initialPageParam: 1,
      getNextPageParam: (lastPage, _allPages, lastPageParam) => {
        if (lastPage.hasNextPage) {
          return lastPageParam + 1;
        }
        return null;
      },
    });

  const mappedAds = data?.pages.reduce(
    (acc: AdDTO[], usersDto) => [...acc, ...usersDto.data],
    [],
  );

  return { data: mappedAds, hasNextPage, isLoading, fetchNextPage, isFetching };
};
