const getters = {
  routes: state => state.permission.routes,
  token: state => state.user.token,
  currentUser: state => state.user.currentUser
}

export default getters
