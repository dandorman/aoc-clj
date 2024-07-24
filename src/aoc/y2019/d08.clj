(ns aoc.y2019.d08
  (:require
    [aoc.util :as u]
    [clojure.string :as str]))

(defn parse-input [input]
  (->> input
       str/trim-newline
       (mapv u/char->long)))

(defn digits->layers [digits & {:keys [width height] :or {width 25 height 6}}]
  (println :width width :height height)
  (->> digits
       (partition width)
       (mapv vec)
       (partition height)
       (mapv vec)))

(defn part-1 [input & {:as opts}]
  (let [digits (parse-input input)
        layers (digits->layers digits opts)
        freqs (map #(->> % (apply concat) frequencies) layers)]
    ((fn [{ones 1 twos 2 :or {ones 0 twos 0}}] (* ones twos)) (first (sort-by #(get % 0 0) freqs)))))

(defn layers->image [layers]
  (let [width (count (ffirst layers))
        height (count (first layers))]
    (reduce (fn [img row]
              (reduce (fn [img col]
                        (let [color (some #(let [c (get-in % [row col])] (when (not= c 2) c)) layers)]
                          (assoc-in img [row col] color)))
                      img
                      (range width)))
            (into [] (repeatedly height #(into [] (range width))))
            (range height))))

(defn part-2 [input & {:as opts}]
  (let [digits (parse-input input)
        layers (digits->layers digits opts)]
    (layers->image layers)))

(defn render [image & {:keys [colors inverted] :or {inverted false}}]
  (let [colors (or colors {0 "⬛" 1 "⬜"})
        colors (if inverted {0 (colors 1) 1 (colors 0)} colors)]
    (doseq [row image]
      (doseq [col row]
        (print (colors col)))
      (println))))
