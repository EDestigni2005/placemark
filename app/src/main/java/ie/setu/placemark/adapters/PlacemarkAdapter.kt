package ie.setu.placemark.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ie.setu.placemark.databinding.CardPlacemarkBinding
import ie.setu.placemark.models.PlacemarkModel
import ie.setu.placemark.R


class PlacemarkAdapter(
    private var placemarks: List<PlacemarkModel>,
    private val listener: OnMarkListener
) : RecyclerView.Adapter<PlacemarkAdapter.MainHolder>() {

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): MainHolder {
        val binding = CardPlacemarkBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return MainHolder(binding)
    }

    override fun onBindViewHolder(holder: MainHolder, position: Int) {
        val placemark = placemarks[position]
        holder.bind(placemark)

        holder.itemView.setOnClickListener {
            listener.onMarkClick(placemark)
        }

        holder.itemView.setOnLongClickListener{
            listener.onMarkLongClick(placemark)
        }
    }

    override fun getItemCount(): Int = placemarks.size

    class MainHolder(
        private val binding: CardPlacemarkBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(placemark: PlacemarkModel) {
            binding.placemarkTitle.text = placemark.title
            binding.description.text = placemark.description
            binding.parkingPrice.text = binding.root.context.getString(
                R.string.parking_price_display,
                placemark.pricePerHour
            )
        }
    }
}