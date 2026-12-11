# Released under the MIT license (see COPYING.MIT for the terms)

SUMMARY = "Sensord with sensord_fusion for Openvario"
DESCRIPTION = "The classic sensord and sensord_fusion (MPU-9150 IMU: \
inertial vario, attitude, heading and wind) in one package. \
sensord.service runs the classic sensord unless sensord.conf says \
'sensord_variant fusion'; see docs/sensord_fusion.md in the repository."

PR = "r21"

S = "${WORKDIR}/git"

inherit systemd

SRC_URI = "git://github.com/psierra117/sensord.git;protocol=https;branch=sensord-fusion"

SRCREV = "0ad91d18a14dde500db449681bf962a29052e4a5"

require sensord.inc

# The sources are GPL-3.0-or-later (file headers; larus/LICENSE is the
# GPL-3.0 text). larus/ (Larus navigator) contains matrix functions of ARM
# CMSIS-DSP under Apache-2.0. LIC_FILES_CHKSUM is set here as a whole:
# the value of sensord.inc expands ${LICENSE}, which only works for a
# single license name.
LICENSE = "GPL-3.0-or-later & Apache-2.0"
LIC_FILES_CHKSUM = " \
	file://main.c;beginline=1;endline=17;md5=1e3f0b5a935dc825d2bf14c094ee042e \
	file://larus/LICENSE;md5=1ebbd3e34237af26da5dc08a4e440464 \
	file://larus/ARM_math/LICENSE-Apache-2.0;md5=89aea4e17d99a7cacdbeed46a0096b10 \
"

# replaces the sensord package: same service, configuration and files
RPROVIDES:${PN} += "sensord"
RREPLACES:${PN} += "sensord"
RCONFLICTS:${PN} += "sensord"

RDEPENDS:${PN} += "bash"

# /opt/bin/sensord becomes the start script, the classic sensord moves to
# /opt/bin/sensord_classic
do_install:append() {
	oe_runmake install-openvario DESTDIR=${D} bindir=${bindir} \
		libexecdir=${libexecdir} datadir=${datadir} \
		sysconfdir=${sysconfdir} ROOT_HOME=${ROOT_HOME}
}

FILES:${PN} += "\
	/opt/bin/sensord_classic \
	/opt/bin/sensord_fusion \
	${bindir}/sensord-variant \
	${bindir}/sensord-fusion-imucal \
	${bindir}/sensord-fusion-vario-mode \
	${bindir}/sensord-fusion-xcsoar \
	${datadir}/sensord-fusion \
	${sysconfdir}/udev/rules.d/99-sensord-gnss.rules \
	${libexecdir}/xcsoar/system-tools \
	${ROOT_HOME}/.xcsoar/Fusion.xci \
"
