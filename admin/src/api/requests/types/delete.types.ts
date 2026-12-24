export interface UserDTO {
  id: string;
  email: string;
  username: string;
  provider: string;
  banned: boolean;
  isUserRegistered: boolean;
  language: string;
  status_info: string;
  createdDate: string;
  updatedDate: string;
  lastLoginDate: string;
  deletedDate: string;
  deviceId: string;
  osVersion: string;
}
