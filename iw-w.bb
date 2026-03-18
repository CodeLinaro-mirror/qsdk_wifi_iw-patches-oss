SUMMARY = "cfg80211 interface configuration utility"
HOMEPAGE = "http://wireless.kernel.org/en/users/Documentation/iw"
LICENSE = "ISC"
SECTION = "console/network"
LIC_FILES_CHKSUM = "file://COPYING;md5=878618a5c4af25e9b93ef0be1a93f774"

PKG_VERSION = "6.9"

FILESEXTRAPATHS:append := "${THISDIR}/patches:"
SRC_URI = "https://www.kernel.org/pub/software/network/iw/iw-${PKG_VERSION}.tar.xz"

SRC_URI[md5sum] = "457c99badf2913bb61a8407ae60e4819"
S = "${WORKDIR}/iw-${PKG_VERSION}"
inherit pkgconfig

DEPENDS += "libnl"

TARGET_CFLAGS = " -fpie -Wall -Werror -O2 -Wno-sign-compare -Wno-misleading-indentation -Wa,--noexecstack"
TARGET_LDFLAGS = "-pie"
EXTRA_OEMAKE = ""

LC_ALL = "C"

do_patch() {
	ls ${THISDIR}/patches_hz_prepend | xargs -I % sh -c 'echo "applying patch "%;patch -d${S} -f -p1 < ${THISDIR}/patches_hz_prepend/%'
	ls ${THISDIR}/patches | xargs -I % sh -c 'echo "applying patch "%;patch -d${S} -f -p1 < ${THISDIR}/patches/%'
	ls ${THISDIR}/patches_hz_append | xargs -I % sh -c 'echo "applying patch "%;patch -d${S} -f -p1 < ${THISDIR}/patches_hz_append/%'
}

do_compile() {
	sed -i 's/-Wsign-compare//g' ${S}/Makefile
	make -C ${S} V=1
}

do_configure() {
	echo "const char iw_version[] = \"${PKG_VERSION}\";" > ${WORKDIR}/iw-${PKG_VERSION}/version.c
	rm -f ${WORKDIR}/iw-${PKG_VERSION}/version.sh
	touch ${WORKDIR}/iw-${PKG_VERSION}/version.sh
	chmod +x ${WORKDIR}/iw-${PKG_VERSION}/version.sh

}
FILES:${PN} += "/usr/sbin/*"

do_install() {
	echo "after compile"
	install -m 0755 -d ${D}/usr/sbin

	cp ${S}/iw_w ${D}/usr/sbin/
}
