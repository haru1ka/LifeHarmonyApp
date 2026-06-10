package com.example.lifeharmonyapp

import android.media.MediaPlayer
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.SeekBar
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.lifeharmonyapp.com.example.lifeharmonyapp.data.model.Meditation
import com.example.lifeharmonyapp.databinding.FragmentPlayerBinding
import java.util.concurrent.TimeUnit

class PlayerFragment : Fragment(R.layout.fragment_player) {

    private var _binding: FragmentPlayerBinding? = null
    private val binding get() = _binding!!

    private var mediaPlayer: MediaPlayer? = null
    private val handler = Handler(Looper.getMainLooper())

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentPlayerBinding.bind(view)
        val meditation = arguments?.getParcelable<Meditation>("meditation_key")

        if (meditation != null) {
            // Если медитация есть — используем её данные
            binding.tvPlayerTitle.text = meditation.title
            binding.tvPlayerAuthor.text = meditation.authorName
            binding.ivPlayerCover.setImageResource(meditation.imageResId)
            setupMediaPlayer(meditation.audioResId)
        } else {
            binding.tvPlayerTitle.text = "ПРАКТИКА ТИШИНЫ"
            binding.tvPlayerAuthor.text = "ЛЮБОВЬ АФАНАСЬЕВА"
            binding.ivPlayerCover.setImageResource(R.drawable.img_player)

            setupMediaPlayer(R.raw.challenge1)
        }

        //setupMediaPlayer()
        setupControls()

        binding.btnClosePlayer.setOnClickListener {
            findNavController().popBackStack()
        }
    }

    private fun setupMediaPlayer(audioResId: Int) {

        mediaPlayer?.release()

        mediaPlayer = MediaPlayer.create(requireContext(), audioResId)

        mediaPlayer?.setOnPreparedListener {
            binding.seekBar.max = it.duration
            binding.tvTotalTime.text = formatTime(it.duration.toLong())
        }

        mediaPlayer?.setOnCompletionListener {
            binding.btnPlayPause.setImageResource(R.drawable.ic_play)
            binding.seekBar.progress = 0
            binding.tvCurrentTime.text = "00:00"
        }

        // Обновляем SeekBar
        updateSeekBar()
    }

    private fun setupControls() {
        // Кнопка закрытия (крестик)
        binding.btnClosePlayer.setOnClickListener {
            findNavController().popBackStack()
        }

        // Кнопка Play/Pause[cite: 7]
        binding.btnPlayPause.setOnClickListener {
            if (mediaPlayer?.isPlaying == true) {
                mediaPlayer?.pause()
                binding.btnPlayPause.setImageResource(R.drawable.ic_play)
            } else {
                mediaPlayer?.start()
                binding.btnPlayPause.setImageResource(R.drawable.ic_pause)
            }
        }

        binding.btnRewind.setOnClickListener {
            val currentPos = mediaPlayer?.currentPosition ?: 0
            mediaPlayer?.seekTo(currentPos - 10000)
        }

        binding.btnForward.setOnClickListener {
            val currentPos = mediaPlayer?.currentPosition ?: 0
            mediaPlayer?.seekTo(currentPos + 10000)
        }

        binding.seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    mediaPlayer?.seekTo(progress)
                    binding.tvCurrentTime.text = formatTime(progress.toLong())
                }
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
    }

    private fun updateSeekBar() {
        if (mediaPlayer?.isPlaying == true) {
            binding.seekBar.progress = mediaPlayer!!.currentPosition
            binding.tvCurrentTime.text = formatTime(mediaPlayer!!.currentPosition.toLong())
        }
        handler.postDelayed({ updateSeekBar() }, 1000)
    }

    private fun formatTime(milliseconds: Long): String {
        return String.format(
            "%02d:%02d",
            TimeUnit.MILLISECONDS.toMinutes(milliseconds),
            TimeUnit.MILLISECONDS.toSeconds(milliseconds) % 60
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        handler.removeCallbacksAndMessages(null)
        mediaPlayer?.release()
        mediaPlayer = null
        _binding = null
    }
}