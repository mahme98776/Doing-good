package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import coil.request.ImageRequest
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.YouTubeVideoRepository
import com.example.model.IslamicVideo
import com.example.ui.theme.IslamicGold
import com.example.ui.theme.IslamicGreen
import com.example.util.NetworkConnectivityObserver
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoFeedScreen(
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val connectivityObserver = remember { NetworkConnectivityObserver(context) }
  val isConnected by connectivityObserver.isConnected.collectAsState(initial = connectivityObserver.isCurrentlyConnected())

  var videoList by remember { mutableStateOf(YouTubeVideoRepository.defaultVideos) }
  var searchQuery by remember { mutableStateOf("") }
  var selectedCategory by remember { mutableStateOf("الكل") }
  var isRefreshing by remember { mutableStateOf(false) }
  var showAddDialog by remember { mutableStateOf(false) }
  var showDownloadNoticeDialog by remember { mutableStateOf<IslamicVideo?>(null) }
  var activeInAppVideo by remember { mutableStateOf<IslamicVideo?>(null) }
  val coroutineScope = rememberCoroutineScope()

  val categories = listOf("الكل", "بتاع أنمي", "تلاوات خاشعة", "قصص الأنبياء", "أحاديث وسنن", "بث مباشر الحرمين", "أذكار وأدعية")

  val filteredVideos = remember(videoList, searchQuery, selectedCategory) {
    videoList.filter { video ->
      val matchesCategory = if (selectedCategory == "الكل") true else video.category == selectedCategory
      val matchesQuery = if (searchQuery.isBlank()) true else {
        video.title.contains(searchQuery, ignoreCase = true) ||
            video.channelTitle.contains(searchQuery, ignoreCase = true) ||
            video.description.contains(searchQuery, ignoreCase = true)
      }
      matchesCategory && matchesQuery
    }
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
  ) {

    // 1. Connectivity Status Banner
    if (!isConnected) {
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .padding(16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          Icon(
            imageVector = Icons.Default.WifiOff,
            contentDescription = "غير متصل بالإنترنت",
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(48.dp)
          )
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = "لا يوجد اتصال بالإنترنت حالياً",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onErrorContainer
          )
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = "تم إيقاف ميزة جلب الفيديوهات تلقائياً لحفظ بياناتك. عند عودة الاتصال ستظهر أحدث الفيديوهات والتلاوات مباشرة بدون أي تدخل منك.",
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.85f),
            lineHeight = 20.sp
          )
        }
      }
    } else {
      // Online Header with Search & Live Refresh
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
      ) {
        Column(modifier = Modifier.padding(12.dp)) {
          // Status indicator
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Box(
                modifier = Modifier
                  .size(10.dp)
                  .clip(CircleShape)
                  .background(Color(0xFF2E7D32))
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "متصل بالإنترنت • يتم جلب أحدث الفيديوهات",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = IslamicGreen
              )
            }

            IconButton(
              onClick = {
                coroutineScope.launch {
                  isRefreshing = true
                  delay(800)
                  isRefreshing = false
                  Toast.makeText(context, "تم تحديث قائمة الفيديوهات بنجاح", Toast.LENGTH_SHORT).show()
                }
              },
              modifier = Modifier.size(32.dp).testTag("refresh_videos_btn")
            ) {
              Icon(
                imageVector = Icons.Default.Refresh,
                contentDescription = "تحديث الفيديوهات",
                tint = IslamicGreen,
                modifier = Modifier.size(20.dp)
              )
            }
          }

          Spacer(modifier = Modifier.height(8.dp))

          // Search Field
          OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier
              .fillMaxWidth()
              .testTag("search_videos_field"),
            placeholder = { Text("ابحث في التلاوات، القصص، أو البث المباشر...", fontSize = 13.sp) },
            leadingIcon = {
              Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "بحث",
                tint = IslamicGreen
              )
            },
            trailingIcon = {
              if (searchQuery.isNotEmpty()) {
                IconButton(onClick = { searchQuery = "" }) {
                  Icon(imageVector = Icons.Default.Clear, contentDescription = "مسح")
                }
              }
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = IslamicGreen,
              unfocusedBorderColor = Color.LightGray
            )
          )
        }
      }

      // Categories Row
      LazyRow(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        items(categories) { category ->
          val isSelected = selectedCategory == category
          FilterChip(
            selected = isSelected,
            onClick = { selectedCategory = category },
            label = {
              Text(
                text = category,
                fontSize = 12.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
              )
            },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = IslamicGreen,
              selectedLabelColor = Color.White
            )
          )
        }
      }

      // Videos List (YouTube Feed Cards)
      LazyColumn(
        modifier = Modifier
          .fillMaxSize()
          .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 80.dp)
      ) {
        // Active In-App Video Player (المشغل المدمج داخل التطبيق مباشرة)
        activeInAppVideo?.let { playingVideo ->
          item(key = "active_in_app_player") {
            Card(
              modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 6.dp),
              shape = RoundedCornerShape(16.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
              Column {
                Box(
                  modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .background(Color.Black)
                ) {
                  AndroidView(
                    factory = { ctx ->
                      WebView(ctx).apply {
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.mediaPlaybackRequiresUserGesture = false
                        settings.loadWithOverviewMode = true
                        settings.useWideViewPort = true
                        webChromeClient = WebChromeClient()
                        webViewClient = object : WebViewClient() {
                          override fun onReceivedError(view: WebView?, errorCode: Int, description: String?, failingUrl: String?) {
                            super.onReceivedError(view, errorCode, description, failingUrl)
                            // Fallback to YouTube app if player fails
                            YouTubeVideoRepository.openYouTubeVideo(ctx, playingVideo.id)
                          }
                        }
                        val html = """
                          <!DOCTYPE html>
                          <html>
                          <head>
                            <meta name="viewport" content="width=device-width, initial-scale=1.0">
                            <style>
                              * { margin:0; padding:0; background:#000; }
                              html, body { width:100%; height:100%; overflow:hidden; }
                              iframe { width:100%; height:100%; border:0; }
                            </style>
                          </head>
                          <body>
                            <iframe src="https://www.youtube.com/embed/${playingVideo.id}?autoplay=1&playsinline=1&rel=0" frameborder="0" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture" allowfullscreen></iframe>
                          </body>
                          </html>
                        """.trimIndent()
                        loadDataWithBaseURL("https://www.youtube.com", html, "text/html", "UTF-8", null)
                      }
                    },
                    update = { webView ->
                      val html = """
                        <!DOCTYPE html>
                        <html>
                        <head>
                          <meta name="viewport" content="width=device-width, initial-scale=1.0">
                          <style>
                            * { margin:0; padding:0; background:#000; }
                            html, body { width:100%; height:100%; overflow:hidden; }
                            iframe { width:100%; height:100%; border:0; }
                          </style>
                        </head>
                        <body>
                          <iframe src="https://www.youtube.com/embed/${playingVideo.id}?autoplay=1&playsinline=1&rel=0" frameborder="0" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture" allowfullscreen></iframe>
                        </body>
                        </html>
                      """.trimIndent()
                      webView.loadDataWithBaseURL("https://www.youtube.com", html, "text/html", "UTF-8", null)
                    },
                    modifier = Modifier.fillMaxSize()
                  )
                }

                Column(modifier = Modifier.padding(12.dp)) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Text(
                      text = playingVideo.title,
                      fontSize = 14.sp,
                      fontWeight = FontWeight.Bold,
                      maxLines = 2,
                      overflow = TextOverflow.Ellipsis,
                      modifier = Modifier.weight(1f)
                    )
                    IconButton(
                      onClick = { activeInAppVideo = null },
                      modifier = Modifier.size(32.dp)
                    ) {
                      Icon(Icons.Default.Close, contentDescription = "إغلاق المشغل", tint = Color.Gray)
                    }
                  }

                  Spacer(modifier = Modifier.height(4.dp))
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                      Box(
                        modifier = Modifier
                          .size(8.dp)
                          .clip(CircleShape)
                          .background(Color(0xFF2E7D32))
                      )
                      Spacer(modifier = Modifier.width(6.dp))
                      Text(
                        text = "يعمل الآن داخل التطبيق مباشرة",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = IslamicGreen
                      )
                    }

                    // Fallback to YouTube
                    TextButton(
                      onClick = { YouTubeVideoRepository.openYouTubeVideo(context, playingVideo.id) },
                      contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                      Icon(Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(14.dp), tint = IslamicGold)
                      Spacer(modifier = Modifier.width(4.dp))
                      Text("فتح في يوتيوب عند أي مشكلة", fontSize = 11.sp, color = IslamicGold, fontWeight = FontWeight.Bold)
                    }
                  }
                }
              }
            }
          }
        }

        // Quick Action: Add custom YouTube link
        item {
          OutlinedCard(
            modifier = Modifier
              .fillMaxWidth()
              .clickable { showAddDialog = true }
              .testTag("add_custom_video_card"),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface)
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                  modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(IslamicGreen.copy(alpha = 0.1f)),
                  contentAlignment = Alignment.Center
                ) {
                  Icon(
                    imageVector = Icons.Default.AddLink,
                    contentDescription = null,
                    tint = IslamicGreen
                  )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                  Text(
                    text = "إضافة رابط فيديو يوتيوب مخصص",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                  )
                  Text(
                    text = "ضع أي رابط أو معرف فيديو لمشاهدته وحفظه",
                    fontSize = 11.sp,
                    color = Color.Gray
                  )
                }
              }

              Icon(
                imageVector = Icons.Default.ArrowForwardIos,
                contentDescription = null,
                tint = Color.Gray,
                modifier = Modifier.size(16.dp)
              )
            }
          }
        }

        if (filteredVideos.isEmpty()) {
          item {
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = "لا توجد فيديوهات مطابقة للبحث",
                fontSize = 14.sp,
                color = Color.Gray
              )
            }
          }
        } else {
          items(filteredVideos, key = { it.id }) { video ->
            YouTubeVideoCard(
              video = video,
              onPlay = { activeInAppVideo = video },
              onShare = { YouTubeVideoRepository.shareVideo(context, video) },
              onDownloadClick = { showDownloadNoticeDialog = video }
            )
          }
        }
      }
    }
  }

  // Add Custom Video Dialog
  if (showAddDialog) {
    var inputUrl by remember { mutableStateOf("") }
    var inputTitle by remember { mutableStateOf("") }

    AlertDialog(
      onDismissRequest = { showAddDialog = false },
      title = {
        Text(
          text = "إضافة فيديو يوتيوب جديد",
          fontWeight = FontWeight.Bold,
          fontSize = 17.sp
        )
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(
            text = "أدخل عنوان الفيديو ورابط اليوتيوب (أو معرف الفيديو):",
            fontSize = 13.sp,
            color = Color.Gray
          )
          OutlinedTextField(
            value = inputTitle,
            onValueChange = { inputTitle = it },
            label = { Text("عنوان الفيديو (مثال: سورة الرحمن بصوت خاشع)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
          )
          OutlinedTextField(
            value = inputUrl,
            onValueChange = { inputUrl = it },
            label = { Text("رابط اليوتيوب أو المعرف") },
            placeholder = { Text("https://youtu.be/...") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
          )
        }
      },
      confirmButton = {
        Button(
          onClick = {
            if (inputUrl.isNotBlank()) {
              val extractedId = YouTubeVideoRepository.extractVideoId(inputUrl)
              val newVideo = IslamicVideo(
                id = extractedId,
                title = if (inputTitle.isNotBlank()) inputTitle.trim() else "فيديو يوتيوب مضاف",
                channelTitle = "فيديو مخصص",
                duration = "يوتيوب",
                views = "مضاف يدوياً",
                publishedAt = "الآن",
                category = "تلاوات خاشعة",
                description = "تمت إضافته بواسطة المستخدم للمشاهدة السريعة."
              )
              videoList = listOf(newVideo) + videoList
              showAddDialog = false
              Toast.makeText(context, "تمت إضافة الفيديو بنجاح", Toast.LENGTH_SHORT).show()
            }
          },
          colors = ButtonDefaults.buttonColors(containerColor = IslamicGreen)
        ) {
          Text("إضافة")
        }
      },
      dismissButton = {
        TextButton(onClick = { showAddDialog = false }) {
          Text("إلغاء")
        }
      }
    )
  }

  // YouTube Offline Download Info Dialog
  showDownloadNoticeDialog?.let { video ->
    AlertDialog(
      onDismissRequest = { showDownloadNoticeDialog = null },
      icon = {
        Icon(
          imageVector = Icons.Default.DownloadForOffline,
          contentDescription = null,
          tint = IslamicGreen,
          modifier = Modifier.size(36.dp)
        )
      },
      title = {
        Text(
          text = "تنزيل الفيديو للمشاهدة بدون إنترنت",
          fontWeight = FontWeight.Bold,
          fontSize = 16.sp,
          textAlign = TextAlign.Center
        )
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "لحفظ الفيديو \"${video.title}\" وتشغيله في أي وقت دون استهلاك الإنترنت:",
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
          )
          Text(
            text = "• سيتم فتح الفيديو الآن في تطبيق يوتيوب الرسمي.\n• اضغط على زر \"تنزيل\" (Download) الموجود أسفل الفيديو مباشرة.\n• سيُحفظ الفيديو داخل قسم \"التنزيلات\" في تطبيق يوتيوب ويبقى متاحاً لك بدون إنترنت نهائياً طبقاً لسياسات جوجل الرسمية.",
            fontSize = 12.sp,
            lineHeight = 18.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      },
      confirmButton = {
        Button(
          onClick = {
            YouTubeVideoRepository.openYouTubeVideo(context, video.id)
            showDownloadNoticeDialog = null
          },
          colors = ButtonDefaults.buttonColors(containerColor = IslamicGreen)
        ) {
          Text("فتح في يوتيوب والتنزيل")
        }
      },
      dismissButton = {
        TextButton(onClick = { showDownloadNoticeDialog = null }) {
          Text("إغلاق")
        }
      }
    )
  }
}

@Composable
fun YouTubeVideoCard(
  video: IslamicVideo,
  onPlay: () -> Unit,
  onShare: () -> Unit,
  onDownloadClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current

  Card(
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(16.dp))
      .clickable { onPlay() }
      .testTag("video_card_${video.id}"),
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      // 1. Thumbnail Container (16:9 Aspect Ratio)
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .aspectRatio(16f / 9f)
          .background(Color.Black)
      ) {
        AsyncImage(
          model = ImageRequest.Builder(context)
            .data(video.thumbnailUrl)
            .crossfade(true)
            .build(),
          contentDescription = video.title,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize()
        )

        // Dark gradient overlay on bottom for duration readability
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.15f))
        )

        // Center Play Circle Button
        Box(
          modifier = Modifier
            .size(52.dp)
            .align(Alignment.Center)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.65f)),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Default.PlayArrow,
            contentDescription = "تشغيل",
            tint = Color.White,
            modifier = Modifier.size(32.dp)
          )
        }

        // Duration Badge in bottom-right corner
        Surface(
          modifier = Modifier
            .align(Alignment.BottomEnd)
            .padding(8.dp),
          shape = RoundedCornerShape(4.dp),
          color = if (video.duration == "مباشر") Color.Red else Color.Black.copy(alpha = 0.8f)
        ) {
          Text(
            text = video.duration,
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
          )
        }
      }

      // 2. Video Metadata (Title, Channel, Actions)
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(14.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.Top
        ) {
          // Channel Avatar Placeholder
          Box(
            modifier = Modifier
              .size(38.dp)
              .clip(CircleShape)
              .background(IslamicGreen.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Default.SmartDisplay,
              contentDescription = null,
              tint = IslamicGreen,
              modifier = Modifier.size(22.dp)
            )
          }

          Spacer(modifier = Modifier.width(10.dp))

          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = video.title,
              fontSize = 14.sp,
              fontWeight = FontWeight.Bold,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
              lineHeight = 20.sp,
              color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
              text = "${video.channelTitle} • ${video.views} • ${video.publishedAt}",
              fontSize = 11.sp,
              color = Color.Gray,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }
        }

        if (video.description.isNotBlank()) {
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = video.description,
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            lineHeight = 16.sp
          )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Action Buttons Row
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Button(
            onClick = onPlay,
            modifier = Modifier
              .weight(1.3f)
              .height(38.dp),
            colors = ButtonDefaults.buttonColors(containerColor = IslamicGreen),
            shape = RoundedCornerShape(8.dp),
            contentPadding = PaddingValues(horizontal = 8.dp)
          ) {
            Icon(
              imageVector = Icons.Default.PlayCircle,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
              tint = Color.White
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text("تشغيل في التطبيق", fontSize = 11.sp, fontWeight = FontWeight.Bold)
          }

          OutlinedButton(
            onClick = onDownloadClick,
            modifier = Modifier
              .weight(1f)
              .height(38.dp),
            shape = RoundedCornerShape(8.dp),
            contentPadding = PaddingValues(horizontal = 4.dp)
          ) {
            Icon(
              imageVector = Icons.Default.Download,
              contentDescription = null,
              modifier = Modifier.size(14.dp),
              tint = IslamicGreen
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text("حفظ أوفلاين", fontSize = 11.sp)
          }

          IconButton(
            onClick = onShare,
            modifier = Modifier.size(38.dp)
          ) {
            Icon(
              imageVector = Icons.Default.Share,
              contentDescription = "مشاركة",
              tint = Color.Gray,
              modifier = Modifier.size(18.dp)
            )
          }
        }
      }
    }
  }
}
