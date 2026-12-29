export function withAuth(Component) {
  return function AuthEnhancedComponent({ isAuthenticated, ...props }) {
    if (!isAuthenticated) {
      return (
        <div className="alert warning" role="alert">
          Access denied. Please log in to view this demonstration.
        </div>
      )
    }
    return <Component {...props} />
  }
}
