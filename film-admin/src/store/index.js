import { useAdminStore } from './admin'

export { useAdminStore }

export function useStore() {
  return {
    admin: useAdminStore()
  }
}

export default {
  useAdminStore
}