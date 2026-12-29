import { useEffect } from 'react'

export default function withLogger(WrappedComponent) {
  function WithLogger(props) {
    useEffect(() => {
      console.log(
        `[withLogger] ${WrappedComponent.displayName || WrappedComponent.name || 'Component'} rendered`,
        props,
      )
    })

    return <WrappedComponent {...props} />
  }

  const wrappedName =
    WrappedComponent.displayName || WrappedComponent.name || 'Component'
  WithLogger.displayName = `withLogger(${wrappedName})`
  return WithLogger
}
