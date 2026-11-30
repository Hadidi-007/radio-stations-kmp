package hadidi.radio.stations.core.network

import hadidi.radio.stations.core.network.mapper.FetchPolicyMapper
import hadidi.radio.stations.core.network.mapper.RemoteBrandMapper
import hadidi.radio.stations.core.network.mapper.RemoteEpisodeMapper
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.bind
import org.koin.dsl.module

val networkModule = module {
    single { createApolloClient(config = get()) }
    factoryOf(::ApolloEpisodesRemoteDataSource) bind EpisodesRemoteDataSource::class
    factoryOf(::ApolloBrandsRemoteDataSource) bind BrandsRemoteDataSource::class

    factoryOf(::FetchPolicyMapper)
    factoryOf(::RemoteBrandMapper)
    factoryOf(::RemoteEpisodeMapper)
}
