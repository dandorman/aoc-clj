(ns aoc.y2024.d14
  (:require
    [clojure.string :as str]))

(defn parse-line [line]
  (let [[_ & numbers] (re-matches #"p=(\d+),(\d+) v=(-?\d+),(-?\d+)" line)
        [x y vx vy] (map ^[String] Long/parseLong numbers)]
    {:pos {:x x :y y}
     :vel {:x vx :y vy}}))

(defn parse-input [input]
  (->> input
       str/split-lines
       (mapv parse-line)))

(defn teleport [dim num]
  (cond
    (< num 0)
    (+ dim num)

    (<= dim num)
    (- num dim)

    :else
    num))

(defn move-robot [{:keys [height width]} {:keys [pos vel] :as robot}]
  (-> robot
      (assoc-in [:pos :x] (teleport width (+ (:x pos) (:x vel))))
      (assoc-in [:pos :y] (teleport height (+ (:y pos) (:y vel))))))

(defn move-robots [dims robots]
  (mapv #(move-robot dims %) robots))

(defn quadrant-fn [{:keys [height width]}]
  (let [mid-x (quot width 2)
        mid-y (quot height 2)]
    (fn [{{:keys [x y]} :pos}]
      (cond
        (and (< x mid-x) (< y mid-y))
        :top-left

        (and (< mid-x x) (< y mid-y))
        :top-right

        (and (< mid-x x) (< mid-y y))
        :bottom-right

        (and (< x mid-x) (< mid-y y))
        :bottom-left))))

(defn safety-factors [dims robots]
  (let [quadrant->robots (-> robots
                             (->> (group-by (quadrant-fn dims)))
                             (dissoc nil))]
    (transduce
      (map count)
      *
      (vals quadrant->robots))))

(defn print-robots [{:keys [height width]} robots]
  (let [pos->robots (update-vals (group-by :pos robots) count)]
    (doseq [y (range height)]
      (doseq [x (range width)]
        (print (get pos->robots {:x x :y y} \.)))
      (println)))
  robots)

(defn part-1 [input dims]
  (let [robots (parse-input input)]
    (->> robots
         (iterate (partial move-robots dims))
         (drop 100)
         first
         (safety-factors dims))))

(defn part-2 [input dims]
  (loop [robots (parse-input input)
         iterations 0]
    (let [pos->robots (group-by :pos robots)]
      (if (= (count pos->robots) (count robots))
        (do
          #_(print-robots dims robots)
          iterations)
        (recur (move-robots dims robots) (inc iterations))))))
