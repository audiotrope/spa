package se.chalmers.group21.spa.view.records;

/**
 * Read-only data for the "add member" panel (AddMemberDetailView). It is created by AddMemberDetailController, so
 * the panel does not depend on the Group entity.
 *
 * @param groupName name of the group that the member is added to, shown in the heading
 * @author Thyra Öfverström
 */

public record AddMemberDetailViewModel(String groupName) {

}
