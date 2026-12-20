package dev.patrickgold.florisboard.app

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform

/**
 * Icons of the introduction, traced from the pictures Khaled sent (contours of the pictures as filled polygons).
 * [data] holds the contours as "x,y;x,y|x,y;..." in a 0..1000 box, filled with the even-odd rule;
 * [width] / [height] are the shares of the box that the icon really covers (the longer side is 1).
 */
internal class IntroGlyph(private val data: String, val width: Float, val height: Float) {
    val path: Path by lazy {
        Path().apply {
            fillType = PathFillType.EvenOdd
            for (contour in data.split('|')) {
                val points = contour.split(';')
                points.forEachIndexed { i, p ->
                    val (x, y) = p.split(',')
                    if (i == 0) moveTo(x.toFloat(), y.toFloat()) else lineTo(x.toFloat(), y.toFloat())
                }
                close()
            }
        }
    }
}

/** Draws [glyph] centered at [center], its longer side [size] units long. */
internal fun DrawScope.drawGlyph(glyph: IntroGlyph, center: Offset, size: Float, color: Color) {
    val left = center.x - glyph.width * size / 2f
    val top = center.y - glyph.height * size / 2f
    withTransform({
        translate(left, top)
        scale(size / 1000f, size / 1000f, pivot = Offset.Zero)
    }) {
        drawPath(glyph.path, color)
    }
}

internal val IntroUserGlyph = IntroGlyph(
    "0,810;0,849;17,895;49,929;78,949;139,973;193,985;373,1000;551,993;617,983;685,963;741,934;776,902;788,880;798,841;795,802;778,761;751,732;715,707;666,688;593,671;439,659;268,663;190,673;117,693;73,712;39,737;15,766|373,0;332,7;263,37;232,59;190,100;163,141;144,190;134,239;134,288;144,339;171,400;207,449;263,493;327,520;361,527;437,527;485,515;537,490;571,466;610,424;634,385;651,344;663,276;661,229;654,193;629,134;600,93;559,54;524,32;473,10;422,0",
    0.798f,
    1.000f,
)

internal val IntroFingerprintGlyph = IntroGlyph(
    "746,714;721,717;696,735;653,859;653,898;662,914;685,930;710,932;723,927;741,912;757,880;789,776;787,748;773,728|422,612;397,610;381,615;363,630;322,751;265,864;268,896;293,923;308,927;333,925;356,909;415,798;456,673;456,653;449,635;438,621|535,349;476,351;426,376;392,415;374,463;376,506;390,526;410,537;438,537;454,531;472,510;481,472;501,454;528,456;546,478;546,553;528,673;490,803;440,909;440,937;449,955;460,966;488,975;510,971;533,952;587,837;633,683;649,569;651,467;637,424;617,395;594,374;567,358|347,240;329,240;308,249;279,277;236,338;213,390;202,438;195,556;184,617;161,685;127,757;132,791;147,810;161,816;193,816;218,800;252,737;279,662;297,578;308,433;329,383;376,327;388,306;388,277;381,263;367,249|481,184;467,200;460,220;465,247;481,268;501,277;558,281;587,290;635,317;683,365;707,408;719,447;721,615;739,635;753,642;771,644;800,633;814,617;821,596;825,517;823,442;805,374;766,304;703,238;633,197;562,177;501,175|111,209;61,299;32,397;20,544;0,619;2,644;20,669;41,678;61,678;82,669;98,651;122,565;129,451;147,365;190,277;245,211;324,152;404,118;474,104;585,109;658,132;726,168;800,234;853,308;880,372;896,460;891,608;866,753;866,778;873,794;889,810;905,816;937,814;961,794;984,701;998,571;1000,460;986,367;959,290;909,204;846,132;787,84;705,39;624,11;549,0;433,5;340,29;247,77;195,116;141,170",
    1.000f,
    0.975f,
)

internal val IntroKeyGlyph = IntroGlyph(
    "864,85;804,44;726,12;666,0;576,0;501,17;431,48;392,75;346,116;288,196;264,252;252,295;245,341;245,416;257,472;254,494;31,717;5,758;0,799;17,913;27,937;46,961;82,981;215,998;259,983;310,937;320,923;317,901;208,785;211,755;232,736;254,736;269,743;368,843;395,847;508,741;620,755;683,751;726,741;768,726;823,697;869,663;910,622;952,564;983,492;1000,412;1000,341;983,262;949,184;915,136|613,247;651,249;692,266;731,305;748,346;748,397;734,436;695,477;649,496;591,494;554,477;521,443;501,395;504,339;521,303;562,264",
    1.000f,
    0.998f,
)
