// Jaideep Dharap (jaideep@cs.ucla.edu)
// Bluetooth Network Interface class for the Jazz Architecture

// Class to represent IP network to Jazz
// Functionality - TBW

package Jazz.Network.Bluetooth;
import java.util.*;
import java.io.*;
import java.net.*;
import java.net.*;

import javax.bluetooth.*;
import javax.obex.*;
import javax.microedition.io.*;

import Jazz.Util.*;
import Jazz.Message.Message;
import Jazz.Network.*;

public class BluetoothSpecifications{

/*
 * All definitions are based on Bluetooth Assigned Numbers
 * of the Bluetooth Specification
 */
long SDP_PSM 	 	= 0x0001;

/*
 * Protocol UUIDs
 */
long SDP_UUID	= 0x0001;
long RFCOMM_UUID	= 0x0003;
long TCS_BIN_UUID	= 0x0005;
long L2CAP_UUID	= 0x0100;
long IP_UUID		= 0x0009;
long UDP_UUID	= 0x0002;
long TCP_UUID	= 0x0004;
long TCS_AT_UUID	= 0x0006;
long OBEX_UUID	= 0x0008;
long FTP_UUID        = 0x000A;
long HTTP_UUID	= 0x000C;
long WSP_UUID	= 0x000E;
long BNEP_UUID	= 0x000F;
long HIDP_UUID	= 0x0011;
long CMTP_UUID	= 0x001B;

/*
 * Service class identifiers of standard services and service groups
 */
long SDP_SERVER_SVCLASS_ID      	= 0x1000;
long BROWSE_GRP_DESC_SVCLASS_ID 	= 0x1001;
long PUBLIC_BROWSE_GROUP             = 0x1002;
long SERIAL_PORT_SVCLASS_ID     	= 0x1101;
long LAN_ACCESS_SVCLASS_ID     	= 0x1102;
long DIALUP_NET_SVCLASS_ID     	= 0x1103;
long IRMC_SYNC_SVCLASS_ID     	= 0x1104;
long OBEX_OBJPUSH_SVCLASS_ID     	= 0x1105;
long OBEX_FILETRANS_SVCLASS_ID     	= 0x1106;
long IRMC_SYNC_CMD_SVCLASS_ID     	= 0x1107;
long HEADSET_SVCLASS_ID	     	= 0x1108;
long CORDLESS_TELEPHONY_SVCLASS_ID  	= 0x1109;
long INTERCOM_SVCLASS_ID  		= 0x1110;
long FAX_SVCLASS_ID  		= 0x1111;
long HEADSET_AGW_SVCLASS_ID  	= 0x1112;
long PANU_SVCLASS_ID  		= 0x1115;
long NAP_SVCLASS_ID  		= 0x1116;
long GN_SVCLASS_ID  			= 0x1117;
long HID_SVCLASS_ID			= 0x1124;
long CIP_SVCLASS_ID			= 0x1128;
long PNP_INFO_SVCLASS_ID  		= 0x1200;
long GENERIC_NETWORKING_SVCLASS_ID  	= 0x1201;
long GENERIC_FILETRANS_SVCLASS_ID  	= 0x1202;
long GENERIC_AUDIO_SVCLASS_ID  	= 0x1203;
long GENERIC_TELEPHONY_SVCLASS_ID  	= 0x1204;

/*
 * Standard profile descriptor identifiers; note these
 * may be identical to some of the service classes defined above
 */
long SERIAL_PORT_PROFILE_ID		= 0x1101;
long LAN_ACCESS_PROFILE_ID     	= 0x1102;
long DIALUP_NET_PROFILE_ID		= 0x1103;
long IRMC_SYNC_PROFILE_ID		= 0x1104;
long OBEX_OBJPUSH_PROFILE_ID		= 0x1105;
long OBEX_FILETRANS_PROFILE_ID	= 0x1106;
long IRMC_SYNC_CMD_PROFILE_ID	= 0x1107;
long HEADSET_PROFILE_ID		= 0x1108;
long CORDLESS_TELEPHONY_PROFILE_ID	= 0x1109;
long INTERCOM_PROFILE_ID		= 0x1110;
long FAX_PROFILE_ID			= 0x1111;
long HEADSET_AGW_PROFILE_ID		= 0x1112;
long PANU_PROFILE_ID  		= 0x1115;
long NAP_PROFILE_ID  		= 0x1116;
long GN_PROFILE_ID  			= 0x1117;
long HID_PROFILE_ID			= 0x1124;
long CIP_PROFILE_ID			= 0x1128;

/*
 * Attribute identifier codes
 */
long SDP_SERVER_RECORD_HANDLE	= 0x0000;

/*
 * Possible values for attribute-id are listed below. 
 * See SDP Spec, section "Service Attribute Definitions" for more details.
 */
long SDP_ATTR_RECORD_HANDLE		= 0x0000;
long SDP_ATTR_SVCLASS_ID_LIST	= 0x0001;
long SDP_ATTR_RECORD_STATE		= 0x0002;
long SDP_ATTR_SERVICE_ID		= 0x0003;
long SDP_ATTR_PROTO_DESC_LIST	= 0x0004;
long SDP_ATTR_BROWSE_GRP_LIST	= 0x0005;
long SDP_ATTR_LANG_BASE_ATTR_ID_LIST	= 0x0006;
long SDP_ATTR_SVCINFO_TTL		= 0x0007;
long SDP_ATTR_SERVICE_AVAILABILITY	= 0x0008;
long SDP_ATTR_PFILE_DESC_LIST	= 0x0009;
long SDP_ATTR_DOC_URL		= 0x000A;
long SDP_ATTR_CLNT_EXEC_URL		= 0x000B;
long SDP_ATTR_ICON_URL		= 0x000C;

long SDP_ATTR_IP_SUBNET		= 0x0200;
long SDP_ATTR_SERVICE_VERSION	= 0x0300;
long SDP_ATTR_SUPPORTED_DATA_STORES_LIST	= 0x0301;
long SDP_ATTR_REMOTE_AUDIO_VOLUME_CONTROL	= 0x0302;
long SDP_ATTR_SUPPORTED_FORMATS_LIST	= 0x0303;
long SDP_ATTR_SECURITY_DESC          = 0x030A;
long SDP_ATTR_NET_ACCESS_TYPE        = 0x030B;
long SDP_ATTR_MAX_NET_ACCESSRATE     = 0x030C;
long SDP_ATTR_IP4_SUBNET		= 0x030D;
long SDP_ATTR_IP6_SUBNET		= 0x030E;

/*
 * These identifiers are based on the SDP spec stating that 
 * "base attribute id of the primary (universal) language must be = 0x0100"
 */
long SDP_PRIMARY_LANG_BASE 		= 0x0100;

long SDP_ATTR_SVCNAME_PRIMARY	= 0x0000 + SDP_PRIMARY_LANG_BASE;
long SDP_ATTR_SVCDESC_PRIMARY	= 0x0001 + SDP_PRIMARY_LANG_BASE;
long SDP_ATTR_PROVNAME_PRIMARY	= 0x0002 + SDP_PRIMARY_LANG_BASE;

/*
 * Other languages should have their own offset; e.g.:
 * long XXXLangBase yyyy
 * long AttrServiceName_XXX	= 0x0000+XXXLangBase
 * ...
 */

/*
 * These attributes are specific to the SDP server only; i.e.,
 * can be present only in the service record of the SDP server
 */
long SDP_ATTR_VERSION_NUM_LIST	= 0x0200;
long SDP_ATTR_SVCDB_STATE		= 0x0201;
long SDP_ATTR_GROUP_ID		= 0x0200;

/*
 * The Data representation in SDP PDUs (pps 339, 340 of BT SDP Spec)
 * These are the exact data type+size descriptor values
 * that go into the PDU buffer.
 *
 * The datatype (leading 5bits) + size descriptor (last 3 bits)
 * is 8 bits. The size descriptor is critical to extract the
 * right number of bytes for the data value from the PDU.
 *
 * For most basic types, the datatype+size descriptor is
 * straightforward. However for constructed types and strings,
 * the size of the data is in the next "n" bytes following the
 * 8 bits (datatype+size) descriptor. Exactly what the "n" is
 * specified in the 3 bits of the data size descriptor.
 *
 * TextString and URLString can be of size 2^{8, 16, 32} bytes
 * DataSequence and DataSequenceAlternates can be of size 2^{8, 16, 32}
 * The size are computed post-facto in the API and are not known apriori
 */
long SDP_DATA_NIL 		= 0x00;
long SDP_UINT8  		= 0x08;
long SDP_UINT16		= 0x09;
long SDP_UINT32		= 0x0A;
long SDP_UINT64		= 0x0B;
long SDP_UINT128		= 0x0C;
long SDP_INT8		= 0x10;
long SDP_INT16		= 0x11;
long SDP_INT32		= 0x12;
long SDP_INT64		= 0x13;
long SDP_INT128		= 0x14;
long SDP_UUID_UNSPEC		= 0x18;
long SDP_UUID16		= 0x19;
long SDP_UUID32		= 0x1A;
long SDP_UUID128		= 0x1C;
long SDP_TEXT_STR_UNSPEC	= 0x20;
long SDP_TEXT_STR8		= 0x25;
long SDP_TEXT_STR16		= 0x26;
long SDP_TEXT_STR32        	= 0x27;
long SDP_BOOL		= 0x28;
long SDP_SEQ_UNSPEC		= 0x30;
long SDP_SEQ8		= 0x35;
long SDP_SEQ16		= 0x36;
long SDP_SEQ32		= 0x37;
long SDP_ALT_UNSPEC		= 0x38;
long SDP_ALT8		= 0x3D;
long SDP_ALT16		= 0x3E;
long SDP_ALT32		= 0x3F;
long SDP_URL_STR_UNSPEC	= 0x40;
long SDP_URL_STR8		= 0x45;
long SDP_URL_STR16		= 0x46;
long SDP_URL_STR32		= 0x47;

/*
 * The PDU identifiers of SDP packets between client and server
 */
long SDP_ERROR_RSP		= 0x01;
long SDP_SVC_SEARCH_REQ 	= 0x02;
long SDP_SVC_SEARCH_RSP 	= 0x03;
long SDP_SVC_ATTR_REQ 	= 0x04;
long SDP_SVC_ATTR_RSP 	= 0x05;
long SDP_SVC_SEARCH_ATTR_REQ	= 0x06;
long SDP_SVC_SEARCH_ATTR_RSP	= 0x07;

/*
 * Some additions to support service registration.
 * These are outside the scope of the Bluetooth specification
 */
long SDP_SVC_REGISTER_REQ 	= 0x75;
long SDP_SVC_REGISTER_RSP 	= 0x76;
long SDP_SVC_UPDATE_REQ	= 0x77;
long SDP_SVC_UPDATE_RSP	= 0x78;
long SDP_SVC_REMOVE_REQ	= 0x79;
long SDP_SVC_REMOVE_RSP	= 0x80;

/*
 * Values of the flags parameter to sdp_record_register
 */
long SDP_RECORD_PERSIST	= 0x01;

/*
 * SDP Error codes
 */
long SDP_INVALID_VERSION		= 0x0001;
long SDP_INVALID_RECORD_HANDLE	= 0x0002;
long SDP_INVALID_SYNTAX		= 0x0003;
long SDP_INVALID_PDU_SIZE		= 0x0004;
long SDP_INVALID_CSTATE		= 0x0005;

/*
 * Jazz Relevant codes
 */
int EXTERNAL_NETWORK_GATEWAY = 2;

}
