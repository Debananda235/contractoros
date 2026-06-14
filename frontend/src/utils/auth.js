export function getHomePath(user) {
  if (!user) return '/login';
  switch (user.portalType) {
    case 'LABOUR':
      return '/portal/labour';
    case 'CLIENT':
      return '/portal/client';
    case 'ENGINEER':
      return '/portal/engineer';
    default:
      return '/';
  }
}

export function isPortalUser(user) {
  return Boolean(user?.portalType);
}
