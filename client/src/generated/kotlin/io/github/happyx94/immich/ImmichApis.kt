// Written by scripts/postprocess.py. Do not edit.
package io.github.happyx94.immich

import io.github.happyx94.immich.apis.APIKeysApi
import io.github.happyx94.immich.apis.ActivitiesApi
import io.github.happyx94.immich.apis.AlbumsApi
import io.github.happyx94.immich.apis.AssetFilesApi
import io.github.happyx94.immich.apis.AssetsApi
import io.github.happyx94.immich.apis.AuthenticationAdminApi
import io.github.happyx94.immich.apis.AuthenticationApi
import io.github.happyx94.immich.apis.ClusterGroupsApi
import io.github.happyx94.immich.apis.ConfigAdminApi
import io.github.happyx94.immich.apis.ConfigPublicApi
import io.github.happyx94.immich.apis.ConfigUserApi
import io.github.happyx94.immich.apis.DatabaseBackupsAdminApi
import io.github.happyx94.immich.apis.DeprecatedApi
import io.github.happyx94.immich.apis.DownloadApi
import io.github.happyx94.immich.apis.DuplicatesApi
import io.github.happyx94.immich.apis.FacesApi
import io.github.happyx94.immich.apis.JobsApi
import io.github.happyx94.immich.apis.LibrariesApi
import io.github.happyx94.immich.apis.MaintenanceAdminApi
import io.github.happyx94.immich.apis.MapApi
import io.github.happyx94.immich.apis.MemoriesApi
import io.github.happyx94.immich.apis.NotificationsAdminApi
import io.github.happyx94.immich.apis.NotificationsApi
import io.github.happyx94.immich.apis.PartnersApi
import io.github.happyx94.immich.apis.PasskeysApi
import io.github.happyx94.immich.apis.PeopleApi
import io.github.happyx94.immich.apis.PluginsApi
import io.github.happyx94.immich.apis.QueuesApi
import io.github.happyx94.immich.apis.SearchApi
import io.github.happyx94.immich.apis.ServerApi
import io.github.happyx94.immich.apis.SessionsApi
import io.github.happyx94.immich.apis.SharedLinksApi
import io.github.happyx94.immich.apis.StacksApi
import io.github.happyx94.immich.apis.SyncApi
import io.github.happyx94.immich.apis.SystemConfigApi
import io.github.happyx94.immich.apis.SystemMetadataApi
import io.github.happyx94.immich.apis.TagsApi
import io.github.happyx94.immich.apis.TimelineApi
import io.github.happyx94.immich.apis.TrashApi
import io.github.happyx94.immich.apis.UploadApi
import io.github.happyx94.immich.apis.UsersAdminApi
import io.github.happyx94.immich.apis.UsersApi
import io.github.happyx94.immich.apis.ViewsApi
import io.github.happyx94.immich.apis.WorkflowsApi

/** [APIKeysApi] bound to this client's base URL and authentication. */
public val ImmichClient.apiKeys: APIKeysApi get() = APIKeysApi(baseUrl, httpClient)

/** [ActivitiesApi] bound to this client's base URL and authentication. */
public val ImmichClient.activities: ActivitiesApi get() = ActivitiesApi(baseUrl, httpClient)

/** [AlbumsApi] bound to this client's base URL and authentication. */
public val ImmichClient.albums: AlbumsApi get() = AlbumsApi(baseUrl, httpClient)

/** [AssetFilesApi] bound to this client's base URL and authentication. */
public val ImmichClient.assetFiles: AssetFilesApi get() = AssetFilesApi(baseUrl, httpClient)

/** [AssetsApi] bound to this client's base URL and authentication. */
public val ImmichClient.assets: AssetsApi get() = AssetsApi(baseUrl, httpClient)

/** [AuthenticationAdminApi] bound to this client's base URL and authentication. */
public val ImmichClient.authenticationAdmin: AuthenticationAdminApi get() = AuthenticationAdminApi(baseUrl, httpClient)

/** [AuthenticationApi] bound to this client's base URL and authentication. */
public val ImmichClient.authentication: AuthenticationApi get() = AuthenticationApi(baseUrl, httpClient)

/** [ClusterGroupsApi] bound to this client's base URL and authentication. */
public val ImmichClient.clusterGroups: ClusterGroupsApi get() = ClusterGroupsApi(baseUrl, httpClient)

/** [ConfigAdminApi] bound to this client's base URL and authentication. */
public val ImmichClient.configAdmin: ConfigAdminApi get() = ConfigAdminApi(baseUrl, httpClient)

/** [ConfigPublicApi] bound to this client's base URL and authentication. */
public val ImmichClient.configPublic: ConfigPublicApi get() = ConfigPublicApi(baseUrl, httpClient)

/** [ConfigUserApi] bound to this client's base URL and authentication. */
public val ImmichClient.configUser: ConfigUserApi get() = ConfigUserApi(baseUrl, httpClient)

/** [DatabaseBackupsAdminApi] bound to this client's base URL and authentication. */
public val ImmichClient.databaseBackupsAdmin: DatabaseBackupsAdminApi get() = DatabaseBackupsAdminApi(baseUrl, httpClient)

/** [DeprecatedApi] bound to this client's base URL and authentication. */
public val ImmichClient.deprecated: DeprecatedApi get() = DeprecatedApi(baseUrl, httpClient)

/** [DownloadApi] bound to this client's base URL and authentication. */
public val ImmichClient.download: DownloadApi get() = DownloadApi(baseUrl, httpClient)

/** [DuplicatesApi] bound to this client's base URL and authentication. */
public val ImmichClient.duplicates: DuplicatesApi get() = DuplicatesApi(baseUrl, httpClient)

/** [FacesApi] bound to this client's base URL and authentication. */
public val ImmichClient.faces: FacesApi get() = FacesApi(baseUrl, httpClient)

/** [JobsApi] bound to this client's base URL and authentication. */
public val ImmichClient.jobs: JobsApi get() = JobsApi(baseUrl, httpClient)

/** [LibrariesApi] bound to this client's base URL and authentication. */
public val ImmichClient.libraries: LibrariesApi get() = LibrariesApi(baseUrl, httpClient)

/** [MaintenanceAdminApi] bound to this client's base URL and authentication. */
public val ImmichClient.maintenanceAdmin: MaintenanceAdminApi get() = MaintenanceAdminApi(baseUrl, httpClient)

/** [MapApi] bound to this client's base URL and authentication. */
public val ImmichClient.map: MapApi get() = MapApi(baseUrl, httpClient)

/** [MemoriesApi] bound to this client's base URL and authentication. */
public val ImmichClient.memories: MemoriesApi get() = MemoriesApi(baseUrl, httpClient)

/** [NotificationsAdminApi] bound to this client's base URL and authentication. */
public val ImmichClient.notificationsAdmin: NotificationsAdminApi get() = NotificationsAdminApi(baseUrl, httpClient)

/** [NotificationsApi] bound to this client's base URL and authentication. */
public val ImmichClient.notifications: NotificationsApi get() = NotificationsApi(baseUrl, httpClient)

/** [PartnersApi] bound to this client's base URL and authentication. */
public val ImmichClient.partners: PartnersApi get() = PartnersApi(baseUrl, httpClient)

/** [PasskeysApi] bound to this client's base URL and authentication. */
public val ImmichClient.passkeys: PasskeysApi get() = PasskeysApi(baseUrl, httpClient)

/** [PeopleApi] bound to this client's base URL and authentication. */
public val ImmichClient.people: PeopleApi get() = PeopleApi(baseUrl, httpClient)

/** [PluginsApi] bound to this client's base URL and authentication. */
public val ImmichClient.plugins: PluginsApi get() = PluginsApi(baseUrl, httpClient)

/** [QueuesApi] bound to this client's base URL and authentication. */
public val ImmichClient.queues: QueuesApi get() = QueuesApi(baseUrl, httpClient)

/** [SearchApi] bound to this client's base URL and authentication. */
public val ImmichClient.search: SearchApi get() = SearchApi(baseUrl, httpClient)

/** [ServerApi] bound to this client's base URL and authentication. */
public val ImmichClient.server: ServerApi get() = ServerApi(baseUrl, httpClient)

/** [SessionsApi] bound to this client's base URL and authentication. */
public val ImmichClient.sessions: SessionsApi get() = SessionsApi(baseUrl, httpClient)

/** [SharedLinksApi] bound to this client's base URL and authentication. */
public val ImmichClient.sharedLinks: SharedLinksApi get() = SharedLinksApi(baseUrl, httpClient)

/** [StacksApi] bound to this client's base URL and authentication. */
public val ImmichClient.stacks: StacksApi get() = StacksApi(baseUrl, httpClient)

/** [SyncApi] bound to this client's base URL and authentication. */
public val ImmichClient.sync: SyncApi get() = SyncApi(baseUrl, httpClient)

/** [SystemConfigApi] bound to this client's base URL and authentication. */
public val ImmichClient.systemConfig: SystemConfigApi get() = SystemConfigApi(baseUrl, httpClient)

/** [SystemMetadataApi] bound to this client's base URL and authentication. */
public val ImmichClient.systemMetadata: SystemMetadataApi get() = SystemMetadataApi(baseUrl, httpClient)

/** [TagsApi] bound to this client's base URL and authentication. */
public val ImmichClient.tags: TagsApi get() = TagsApi(baseUrl, httpClient)

/** [TimelineApi] bound to this client's base URL and authentication. */
public val ImmichClient.timeline: TimelineApi get() = TimelineApi(baseUrl, httpClient)

/** [TrashApi] bound to this client's base URL and authentication. */
public val ImmichClient.trash: TrashApi get() = TrashApi(baseUrl, httpClient)

/** [UploadApi] bound to this client's base URL and authentication. */
public val ImmichClient.upload: UploadApi get() = UploadApi(baseUrl, httpClient)

/** [UsersAdminApi] bound to this client's base URL and authentication. */
public val ImmichClient.usersAdmin: UsersAdminApi get() = UsersAdminApi(baseUrl, httpClient)

/** [UsersApi] bound to this client's base URL and authentication. */
public val ImmichClient.users: UsersApi get() = UsersApi(baseUrl, httpClient)

/** [ViewsApi] bound to this client's base URL and authentication. */
public val ImmichClient.views: ViewsApi get() = ViewsApi(baseUrl, httpClient)

/** [WorkflowsApi] bound to this client's base URL and authentication. */
public val ImmichClient.workflows: WorkflowsApi get() = WorkflowsApi(baseUrl, httpClient)
