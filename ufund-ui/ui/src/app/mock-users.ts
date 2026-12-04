export interface User {
  username: string;
  pin: string;
  role: 'user' | 'manager';
}