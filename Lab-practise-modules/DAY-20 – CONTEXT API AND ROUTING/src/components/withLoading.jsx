export function withLoading(Component) {
  return function LoadingEnhancedComponent({ loading, ...props }) {
    if (loading) return <div className="loading" role="status">Loading...</div>
    return <Component {...props} />
  }
}
