package hadidi.radio.stations.core.network

import com.apollographql.apollo.api.ApolloResponse
import com.apollographql.apollo.api.Error
import com.apollographql.apollo.api.Operation

/**
 * Returns the operation's root field, so a server failure never reads as an empty success:
 * - a transport failure (no network, HTTP error, timeout) is rethrown as is;
 * - a GraphQL error that left the root field null fails the read with the server's messages.
 *
 * Errors deeper in the tree are tolerated: the root field still holds data, and the mappers skip
 * the items the server could not resolve.
 */
internal fun <D : Operation.Data, F : Any> ApolloResponse<D>.rootFieldOrThrow(rootField: (D) -> F?): F? {
    exception?.let { throw it }
    val field = data?.let(rootField)
    if (field == null && hasErrors()) {
        throw RemoteGraphQlException(messages = errors.orEmpty().map(Error::message))
    }
    return field
}

internal class RemoteGraphQlException(val messages: List<String>) :
    Exception("GraphQL errors: ${messages.joinToString(separator = "; ")}")
