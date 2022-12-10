(ns aoc.y2022.d09
  (:require
    [clojure.string :as str]))

(defn render-rope [{:keys [rope locations]}]
  (let [min-max (juxt (partial apply min) (partial apply max))
        [min-x max-x] (min-max (concat (map :x rope) (map :x locations)))
        [min-y max-y] (min-max (concat (map :y rope) (map :y locations)))
        location-map (reduce (fn [m {:keys [x y]}] (assoc m [x y] \#)) locations)
        location-map (assoc location-map [0 0] \s)
        rope-map (reduce-kv (fn [m idx {:keys [x y]}]
                              (let [old (get m [x y])
                                    new (cond
                                          (nil? old) idx
                                          (#{\s \#} old) idx
                                          :else old)]
                                (assoc m [x y]
                                         (if (zero? new) "H" new))))
                            location-map
                            rope)]
    (doseq [y (range (inc max-y) (dec min-y) -1)]
      (doseq [x (range min-x (inc max-x))]
        (print (get rope-map [x y] \.)))
      (println))
    (println)))

(defn move-tail [{hx :x hy :y} {tx :x ty :y :as tail}]
  (let [xd (abs (- hx tx))
        yd (abs (- hy ty))]
    (cond
      (and (< 1 xd) (< 1 yd))
      {:x (/ (+ hx tx) 2) :y (/ (+ hy ty) 2)}

      (< 1 xd) {:x (/ (+ hx tx) 2) :y hy}
      (< 1 yd) {:x hx :y (/ (+ hy ty) 2)}

      :else tail)))

(defn move-head [update-head {:keys [rope locations]}]
  (let [[head & tail] rope
        head (update-head head)
        rope (reduce (fn [r knot]
                       (let [prev (peek r)]
                         (conj r (move-tail prev knot))))
                     [head]
                     tail)]
    {:rope rope
     :locations (conj locations (peek rope))}))

(defn handle-command [state command]
  (let [[dir amt] (str/split command #" ")
        amt (Long/parseLong amt)
        update-head (partial move-head (case dir
                                         "R" #(update % :x inc)
                                         "L" #(update % :x dec)
                                         "U" #(update % :y inc)
                                         "D" #(update % :y dec)))]
    (->> state
         (iterate update-head)
         (drop amt)
         first)))

(defn part-1 [input]
  (let [commands (str/split-lines input)]
    (->> commands
         (reduce handle-command
                 {:rope (into [] (repeat 2 {:x 0 :y 0}))
                  :locations #{{:x 0 :y 0}}})
         :locations
         count)))

(defn part-2 [input]
  (let [commands (str/split-lines input)]
    (->> commands
         (reduce handle-command
                 {:rope (into [] (repeat 10 {:x 0 :y 0}))
                  :locations #{{:x 0 :y 0}}})
         :locations
         count)))
