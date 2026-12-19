(ns sclj.test-runner
  (:require [clojure.test :as t]
            [sclj.core-test]))

#?(:cljs
   (do
     (enable-console-print!)
     (defmethod t/report [:cljs.test/default :end-run-tests] [m]
       (js/process.exit (if (t/successful? m) 0 1)))))

(defn -main [& _]
  #?(:cljs
     (t/run-tests 'sclj.core-test)
     :default
     (when-not (t/successful? (t/run-tests 'sclj.core-test))
       #?(:clj (System/exit 1)
          :jank (cpp/exit (cpp/int. 1))))))

#?(:cljs
   (set! *main-cli-fn* -main))
