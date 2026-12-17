export default function access(initialState: { currentUser?: API.LoginUserVO }) {
  const role = initialState?.currentUser?.userRole;
  const isAdmin = role === 'admin';
  return {
    canAdmin: isAdmin,
    /** 个人调用额度：仅普通用户可见 */
    canSeeQuota: !!role && !isAdmin,
  };
}
