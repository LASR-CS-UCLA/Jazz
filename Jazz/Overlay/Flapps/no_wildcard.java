/*------------------------------------------------------------------------
 * no_wildcard.java
 *
 * (c) 2000-2002 Scott Michel and The Aerospace Corporation
 * All Rights Reserved.
 *
 * Licensing of this source code is not yet determined. Copying,
 * publication, or redistribution in any form is strictly prohibited.
 *
 * $Id: no_wildcard.java,v 1.1.1.1 2003/01/09 22:51:11 scottm Exp $
 *----------------------------------------------------------------------*/
/**
 * @file   jni/example/no_wildcard.java
 * @author Scott Michel <scottm@cs.ucla.edu>
 * @date   Sun May 26 22:57:39 2002
 * @ingroup jni_impl
 * 
 * @brief No wildcard component exception
 */
package Jazz.Overlay.Flapps;

import java.lang.Exception;

/// No wildcard component exception
/**
 * @ingroup jni_impl
 *
 * This exception is raised when wildcards are not permitted in a decomposed
 * name.
 */

public class no_wildcard extends Exception
{
  /// Default constructor
  public no_wildcard()
  {
    super();
  }

  /// Exception with a reason string
  public no_wildcard(String reason)
  {
    super(reason);
  }
}
