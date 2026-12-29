import { useEffect } from 'react'

export function withPageTitle(title, Component) {
  return function PageTitleEnhancedComponent(props) {
    useEffect(() => {
      const previousTitle = document.title
      document.title = title
      return () => {
        document.title = previousTitle
      }
    }, [])
    return <Component {...props} />
  }
}
